package com.gft.ms_clinica.domain.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gft.ms_clinica.domain.dto.request.*;
import com.gft.ms_clinica.domain.dto.response.AtendimentoResponse;
import com.gft.ms_clinica.domain.dto.response.MessageResponse;
import com.gft.ms_clinica.domain.dto.response.PacienteResponse;
import com.gft.ms_clinica.domain.model.Consulta;
import com.gft.ms_clinica.domain.model.Enum.TipoExame;
import com.gft.ms_clinica.domain.model.Medico;
import com.gft.ms_clinica.domain.model.User;
import com.gft.ms_clinica.domain.repository.ConsultaRepository;
import com.gft.ms_clinica.domain.repository.MedicoRepository;
import com.gft.ms_clinica.domain.service.client.CentroCirurgicoClient;
import com.gft.ms_clinica.domain.service.client.DoencaSintomaClient;
import com.gft.ms_clinica.domain.service.client.PacienteClient;
import com.gft.ms_clinica.exceptions.ResourceNotFound;
import com.gft.ms_clinica.producer.PacienteProducer;
import feign.Response;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.web.firewall.RequestRejectedException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ClinicaService {

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private DoencaSintomaClient doencaSintomaClient;

    @Autowired
    private MotorDiagnostico runDiagnostics;

    @Autowired
    private PacienteClient pacienteClient;

    @Autowired
    private CentroCirurgicoClient centroCirurgicoClient;

    @Autowired
    private PacienteProducer pacienteProducer;

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${keycloak.client}")
    private String client;
    @Value("${keycloak.user}")
    private String user;
    @Value("${keycloak.pass}")
    private String pass;
    @Value("${keycloak.grantype}")
    private String granType;



    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public Consulta buscarConsultaPorId(String id) {
        Consulta consulta = consultaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Consulta não encontrada com o ID: " + id));
        return consulta;
    }

    public List<Consulta> listarConsultas() {
        return consultaRepository.findAll();
    }



    public MessageResponse salvarAgendamento(ConsultaDTO dto, HttpServletRequest request) throws IOException {
        String token = extractToken(request);
        String cpfFormatted = cpfFormatter(dto.paciente().cpf());

        Response responseBusca = pacienteClient.buscarPorCpf(cpfFormatted, token);
        PacienteResponse paciente = null;

        try {
            if (responseBusca.status() == 200) {
                if (responseBusca.body() != null) {
                    paciente = objectMapper.readValue(
                            responseBusca.body().asInputStream(),
                            PacienteResponse.class
                    );
                }
            } else if (responseBusca.status() == 404) {
                PacienteDTO pacienteDTO = new PacienteDTO(
                        dto.paciente().nome(),
                        cpfFormatted,
                        dto.paciente().dataNascimento(),
                        dto.paciente().sexo()
                );
                User entryUser = new User(client, user, pass, granType);
                String tokenWithHighCredential = tokenService.getToken(entryUser).token();
                String tokenWithBearer = "Bearer " + tokenWithHighCredential;

                Response responseSalvar = pacienteClient.salvarPaciente(pacienteDTO, tokenWithBearer);

                try {
                    if (responseSalvar.status() == 201 || responseSalvar.status() == 200) {
                        paciente = objectMapper.readValue(
                                responseSalvar.body().asInputStream(),
                                PacienteResponse.class
                        );
                    } else {
                        throw new RuntimeException("Falha ao criar paciente. Status: " + responseSalvar.status());
                    }
                } finally {
                    responseSalvar.close();
                }
            }
        } finally {
            responseBusca.close();
        }
        if (paciente == null) {
            throw new ResourceNotFound("Não foi possível recuperar ou cadastrar o paciente.");
        }

        LocalDate dataConsulta = dto.dataConsulta();
        LocalTime horaConsulta = dto.horaConsulta();

        List<Medico> medicos = medicoRepository.findAllByEspecialidade(dto.especialidadeMedica());
        if (medicos.isEmpty()) {
            throw new ResourceNotFound("Nenhum médico encontrado para esta especialidade.");
        }
        Medico medico = validarAgendaPaciente(dataConsulta, horaConsulta, medicos);

        Consulta consulta = new Consulta();
        consulta.setIdPaciente(paciente.id());
        consulta.setDataConsulta(dataConsulta);
        consulta.setHoraConsulta(horaConsulta);
        consulta.setMedico(medico);

        consultaRepository.save(consulta);

        pacienteProducer.sendIdToMsPacienteRelateOnList(
                new SendPacienteDTO(consulta.getIdPaciente(), consulta.getId())
        );

        pacienteProducer.sendIdToAgendamentos(new IdDTO(consulta.getId()));

        var mensagem = "Consulta agendada com sucesso para "+medico.getEspecialidade().getDescricao()+" com o(a) "+
                medico.getNomeMedico()+" as "+horaConsulta+" do dia "+formatDate(dataConsulta);

        return new MessageResponse(
                consulta.getId(),
                mensagem
        );
    }
    public AtendimentoResponse realizarConsulta(AtendimentoDTO dto, HttpServletRequest request) throws IOException {

        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        List<DoencaDTO> doencas = doencaSintomaClient.buscarTodos(token);

        runDiagnostics.setDoencas(doencas);
        AtendimentoResponse possiveisSintomas = runDiagnostics.sugerirDoencas(dto, request);

        List<String> examesMarcadosIds = new ArrayList<>();
        List<String> examesAltaComplexidadeNomes = new ArrayList<>();

        boolean isEmergencia = possiveisSintomas.getGravidade().getPeso() > 3;

        String tokenWithHighCredential = null;
        String tokenWithBearer = null;
        boolean pacienteVerificado = false;

        for (TipoExame exame : possiveisSintomas.getExamesNecessarios()) {

            if (exame.isAltaComplexidade()) {
                examesAltaComplexidadeNomes.add(exame.toString());
            }
            if (exame.isAltaComplexidade() && isEmergencia) {

                if (tokenWithHighCredential == null) {
                    User entryUser = new User(client, user, pass, granType);
                    tokenWithHighCredential = tokenService.getToken(entryUser).token();
                    tokenWithBearer = "Bearer " + tokenWithHighCredential;
                }

                if (!pacienteVerificado) {

                    String cpfBusca = cpfFormatter(dto.cpf());


                    try (Response responseCheck =
                                 pacienteClient.buscarPorCpf(cpfBusca, "Bearer "+tokenWithHighCredential)) {

                        if (responseCheck.status() == 200 || responseCheck.status() == 201) {
                            pacienteVerificado = true;
                        } else {
                            String errorDetails = "Sem detalhes";
                            if (responseCheck.body() != null) {
                                try (InputStream bodyIs = responseCheck.body().asInputStream()) {
                                    errorDetails = new String(bodyIs.readAllBytes(), StandardCharsets.UTF_8);
                                }
                            }

                            throw new ResourceNotFound(
                                    "ERRO CRÍTICO: Paciente não encontrado no MS-Paciente. " +
                                            "CPF: " + cpfBusca +
                                            " | Status: " + responseCheck.status() +
                                            " | Detalhe: " + errorDetails
                            );
                        }

                    } catch (Exception e) {
                        if (e instanceof RuntimeException) {
                            throw (RuntimeException) e;
                        }
                        throw new RuntimeException(
                                "Falha de comunicação ao verificar paciente CPF " + cpfBusca, e
                        );
                    }
                }
                if (pacienteVerificado) {
                    ProcedimentoCreateDTO procedimentoCreateDTO = new ProcedimentoCreateDTO(
                            dto.cpf(),
                            exame,
                            possiveisSintomas.getGravidade()
                    );

                    try (Response responseProc = centroCirurgicoClient.criarProcedimento(procedimentoCreateDTO, tokenWithBearer)) {

                        if (responseProc.status() == 200 || responseProc.status() == 201) {
                            if (responseProc.body() != null) {
                                MessageResponse messageResponse = objectMapper.readValue(
                                        responseProc.body().asInputStream(),
                                        MessageResponse.class
                                );
                                if (messageResponse != null) {
                                    examesMarcadosIds.add(messageResponse.idConsultaOrExame());
                                }
                            }
                        } else {
                            System.err.println("Falha ao agendar exame " + exame + ". Status: " + responseProc.status());
                        }
                    } catch (Exception e) {
                        System.err.println("Erro de comunicação ao criar procedimento: " + e.getMessage());
                    }
                }
            }
        }
        StringBuilder mensagemFinal = new StringBuilder();

        if (!examesMarcadosIds.isEmpty()) {
            mensagemFinal.append("ALERTA CRÍTICO: Paciente em estado ")
                    .append(possiveisSintomas.getGravidade())
                    .append(". Procedimentos criados automaticamente. ")
                    .append("Acesse o painel e confirme horários para os IDs: ")
                    .append(String.join(", ", examesMarcadosIds))
                    .append(". ");
        } else if (!examesAltaComplexidadeNomes.isEmpty()) {
            mensagemFinal.append("Atenção: Os seguintes exames requerem autorização prévia médica: ")
                    .append(String.join(", ", examesAltaComplexidadeNomes))
                    .append(". ");
        } else {
            mensagemFinal.append("Segue a lista de exames de rotina recomendados.");
        }
        possiveisSintomas.setMensagem(mensagemFinal.toString());

        pacienteProducer.sendIdToMsPacienteToDeleteConsulta(new IdDTO(dto.idConsulta()));
        deletarConsulta(dto.idConsulta());

        return possiveisSintomas;
    }
    public MessageResponse alterarDataOuHoraAgendamentoCompleto(String id, ChangeDateTimeDTO dto){
        Consulta consulta = buscarConsultaPorId(id);
        consulta.setDataConsulta(dto.dataConsulta());
        consulta.setHoraConsulta(dto.horaConsulta());
        consultaRepository.save(consulta);
        String message = "A consulta de Id "+consulta.getId()+" foi reagendada para "+consulta.getDataConsulta()+" as "+consulta.getHoraConsulta()+" horas.";
        return new MessageResponse(
                consulta.getId(),
                message
        );
    }
    public MessageResponse alterarDataOuHoraAgendamentoParcial(String id, ChangeDateTimeDTO dto){
        Consulta consulta = buscarConsultaPorId(id);

        if(dto.dataConsulta() != null){
            consulta.setDataConsulta(dto.dataConsulta());
        }
        if (dto.horaConsulta() != null) {
            consulta.setHoraConsulta(dto.horaConsulta());
        }
        consultaRepository.save(consulta);
        String message = "A consulta de Id "+consulta.getId()+" foi reagendada para "+consulta.getDataConsulta()+" as "+consulta.getHoraConsulta()+" horas.";
        return new MessageResponse(
                consulta.getId(),
                message
        );
    }

    public void deletarConsulta(String id){
        Consulta consulta = buscarConsultaPorId(id);
        consultaRepository.delete(consulta);
    }

    private Medico validarAgendaPaciente(LocalDate data, LocalTime horaNova, List<Medico> medicosDisponiveis) {
        List<Medico> medicosComHorarioLivre = new ArrayList<>();

        for (Medico medico : medicosDisponiveis) {
            List<Consulta> consultasDoDiaEHora = consultaRepository.findAllByDataConsultaAndMedico(data, medico);
            boolean horarioDisponivel = true;

            for (Consulta consulta : consultasDoDiaEHora) {
                LocalTime horaExistente = consulta.getHoraConsulta();
                long diferenca = Math.abs(Duration.between(horaExistente, horaNova).toMinutes());

                if (diferenca < 60) { // conflito de horário
                    horarioDisponivel = false;
                    break;
                }
            }

            if (horarioDisponivel) {
                medicosComHorarioLivre.add(medico);
            }
        }

        if (medicosComHorarioLivre.isEmpty()) {
            String nomesMedicos = medicosDisponiveis.stream()
                    .map(Medico::getNomeMedico)
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("Nenhum");
            throw new RequestRejectedException(
                    "Todos os médicos dessa especialidade estão com horários ocupados. Médicos: " + nomesMedicos
            );
        }

        // Retorna aleatoriamente um médico disponível
        int index = ThreadLocalRandom.current().nextInt(medicosComHorarioLivre.size());
        return medicosComHorarioLivre.get(index);
    }

    private String extractToken(HttpServletRequest request) {
        return request.getHeader(HttpHeaders.AUTHORIZATION);
    }

    private static String cpfFormatter(String cpf){
        for(char c : cpf.toCharArray()){
            if(Character.isLetter(c)){
                throw new IllegalArgumentException("O CPF deve ser composto apenas de números");
            }
        }

        return cpf.trim().replace(".", "").replace("-","");
    }

    private static String formatDate(LocalDate data) {
        return data.format(DATE_FORMATTER);
    }




}
