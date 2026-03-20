package com.gft.ms_c_cirurgico_lab_exames.domain.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.request.ExameDTO;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.request.PacienteDTO;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.request.SendPacienteDTO;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.response.MessageResponse;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.response.PacienteResponse;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum.TipoExame;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Exame;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.User;
import com.gft.ms_c_cirurgico_lab_exames.domain.repository.ExameRepository;
import com.gft.ms_c_cirurgico_lab_exames.domain.service.client.PacienteClient;
import com.gft.ms_c_cirurgico_lab_exames.exception.ResourceNotFound;
import com.gft.ms_c_cirurgico_lab_exames.producer.CCLabExProducer;
import feign.Response;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.web.firewall.RequestRejectedException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class LabExamesService {

    @Autowired
    private ExameRepository exameRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PacienteClient pacienteClient;

    @Autowired
    private CCLabExProducer ccLabExProducer;

    @Autowired
    private TokenService tokenService;

    @Value("${keycloak.client}")
    private String client;
    @Value("${keycloak.user}")
    private String user;
    @Value("${keycloak.pass}")
    private String pass;
    @Value("${keycloak.grantype}")
    private String granType;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public Exame findByIdExame(String id){
        Exame exame = exameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Exame com id "+id+" não encontrado na base de dados."));
        return exame;
    }

    public List<Exame> findAll(){
        return exameRepository.findAll();
    }

    public MessageResponse salvarExame(ExameDTO dto, HttpServletRequest request) throws IOException {

        String token = extractToken(request);
        String cpfFormatted = cpfFormatter(dto.paciente().cpf());

        Response responseBusca = pacienteClient.buscarPorCpf(cpfFormatted, token);
        PacienteResponse paciente = null;

        try {
            int status = responseBusca.status();
            if (status == 200) {
                if (responseBusca.body() != null) {
                    try (InputStream is = responseBusca.body().asInputStream()) {
                        paciente = objectMapper.readValue(is, PacienteResponse.class);
                    }
                }
            } else if (status == 404) {
                PacienteDTO pacienteDTO = new PacienteDTO(
                        dto.paciente().nome(),
                        cpfFormatted,
                        dto.paciente().dataNascimento(),
                        dto.paciente().sexo()
                );

                User entryUser = new User(client, user, pass, granType);
                String tokenWithHighCredential = tokenService.getToken(entryUser).token();
                String tokenWithBearer = "Bearer " + tokenWithHighCredential;

                try (Response responseSalvar = pacienteClient.salvarPaciente(pacienteDTO, tokenWithBearer)) {
                    if (responseSalvar.status() == 201 || responseSalvar.status() == 200) {
                        if (responseSalvar.body() != null) {
                            try (InputStream is = responseSalvar.body().asInputStream()) {
                                paciente = objectMapper.readValue(is, PacienteResponse.class);
                            }
                        }
                    } else {
                        throw new RuntimeException("Falha ao criar paciente. Status: " + responseSalvar.status());
                    }
                }
            } else {
                throw new RuntimeException("Erro inesperado ao buscar paciente. Status: " + status);
            }
        } finally {
            responseBusca.close();
        }

        if (paciente == null) {
            throw new ResourceNotFound("Não foi possível recuperar ou cadastrar o paciente.");
        }

        if(dto.exame().isAltaComplexidade()){
            throw new IllegalArgumentException("O Exame "+dto.exame()+" é um exame de alta complexidade, " +
                    "e deve ser solicitado por um médico responsável.");
        }

        LocalDate dataExame = dto.dataConsulta();
        LocalTime horaExame = dto.horaConsulta();


        validarAgendaPaciente(
                dataExame,
                horaExame,
                dto.exame()
        );

        Exame exame = new Exame();
        exame.setIdPaciente(paciente.id());
        exame.setDataExame(dataExame);
        exame.setHoraExame(horaExame);
        exame.setExame(dto.exame());

        exameRepository.save(exame);

        ccLabExProducer.sendExamToPaciente(new SendPacienteDTO(exame.getIdPaciente(), exame.getId()));

        String message = "Agendamento de "+exame.getExame().getDescricao()+" realizado com sucesso para "+dataExame+" as "+horaExame;

        MessageResponse messageResponse = new MessageResponse(
                exame.getId(),
                message
        );

        return messageResponse;
    }
    private void validarAgendaPaciente(LocalDate data, LocalTime horaNova, TipoExame exame ) {
        LocalDate hoje = LocalDate.now();
        LocalTime agora = LocalTime.now();

        if (data.isBefore(hoje) || (data.equals(hoje) && horaNova.isBefore(agora))) {
            throw new RequestRejectedException("Agende um horário futuro.");
        }

        List<Exame> examesDoDia = exameRepository.findAllByDataExameAndExame(data, exame);
        for (Exame tipoExame : examesDoDia) {
            LocalTime horaExistente = tipoExame.getHoraExame();
            long diferenca = Math.abs(Duration.between(horaExistente, horaNova).toMinutes());

            if (diferenca < 60) {
                throw new RequestRejectedException(
                        "Já existe um exame marcado para " + horaExistente + " no dia " + data + " para " + exame.getDescricao() +
                                ". Por favor, escolha outro horário com 1 hora de intervalo."
                );
            }
        }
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

    private static LocalDate parseDate(String data) {
        return LocalDate.parse(data, DATE_FORMATTER);
    }

    private static String formatDate(LocalDate data) {
        return data.format(DATE_FORMATTER);
    }

    private static LocalTime parseTime(String hora) {
        return LocalTime.parse(hora, TIME_FORMATTER);
    }

    private static String formatTime(LocalTime hora) {
        return hora.format(TIME_FORMATTER);
    }

}
