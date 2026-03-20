package com.gft.ms_c_cirurgico_lab_exames.domain.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.request.ProcedimentoCreateDTO;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.request.ProcedimentoMarcarDTO;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.response.MessageResponse;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.response.PacienteResponse;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum.TipoExame;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Procedimento;
import com.gft.ms_c_cirurgico_lab_exames.domain.repository.ProcedimentosRepository;
import com.gft.ms_c_cirurgico_lab_exames.domain.service.client.PacienteClient;
import com.gft.ms_c_cirurgico_lab_exames.exception.ResourceNotFound;
import feign.Response;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.web.firewall.RequestRejectedException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CentroCirurgicoService {

    @Autowired
    private ProcedimentosRepository procedimentosRepository;

    @Autowired
    private PacienteClient pacienteClient;

    @Autowired
    private ObjectMapper objectMapper;

    private static final int PESO_EMERGENCIA = 4;

    public Procedimento findById(String id){
        Procedimento procedimento = procedimentosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Procedimento de ID "+id+" não encontrado na base de dados."));
        return procedimento;
    }

    public List<Procedimento> findAll(){
        return procedimentosRepository.findAll();
    }

    public MessageResponse criarProcedimento(ProcedimentoCreateDTO dto, HttpServletRequest request) throws IOException {

        if(!dto.procedimento().isAltaComplexidade()){
            List<String> examesProcs = new ArrayList<>();
            for(TipoExame ex: TipoExame.values()){
                if(ex.isAltaComplexidade()){
                    examesProcs.add(ex.getDescricao());
                }
            }
            String formatado = examesProcs.stream()
                    .collect(Collectors.joining(", "));
            throw new RequestRejectedException("O Exame selecionado não e um procedimento de alta complexidade." +
                    " A seguir uma lista completa dos exame aceitos: "+
                    formatado);
        }
        String token = extractToken(request);
        String cpfFormatted = cpfFormatter(dto.cpfPaciente());
        Response response = pacienteClient.buscarPorCpf(cpfFormatted, token);
        PacienteResponse paciente = null;
        try {
            if(response.status() == 200){
                paciente = objectMapper.readValue(
                        response.body().asInputStream(),
                        PacienteResponse.class
                );
            }else if(response.status() == 404){
                throw new ResourceNotFound("Paciente com CPF "+cpfFormatted+" não encontrado.");
            }
        } finally {
            response.close();
        }

        if(paciente == null){
            throw new ResourceNotFound("Paciente não encontrado!");
        }

        Procedimento procedimento = new Procedimento();
        procedimento.setIdPaciente(paciente.id());
        procedimento.setGravidade(dto.gravidadePaciente());
        procedimento.setProcedimento(dto.procedimento());
        procedimentosRepository.save(procedimento);
        String message = "Procedimento criado com sucesso na base de dados, marque data e hora";
        return new MessageResponse(
                procedimento.getId(),
                message
        );
    }

    @Transactional
    public MessageResponse marcarProcedimento(ProcedimentoMarcarDTO dto, HttpServletRequest request) throws IOException {
        String token = extractToken(request);
        String cpfFormatted = cpfFormatter(dto.cpf());

        Response response = pacienteClient.buscarPorCpf(cpfFormatted, token);
        try {
            if (response.status() == 200) {
                objectMapper.readValue(response.body().asInputStream(), PacienteResponse.class);
            } else if (response.status() == 404) {
                throw new ResourceNotFound("Paciente com CPF " + cpfFormatted + " não encontrado.");
            }
        } finally {
            response.close();
        }

        Procedimento procedimento = procedimentosRepository.findById(dto.idProcedimento())
                .orElseThrow(() -> new ResourceNotFound("Procedimento não encontrado na base de dados."));

        procedimento.setDataProcedimento(dto.dataProcedimento());
        procedimento.setHoraProcedimento(dto.horaProcedimento());

        agendarProcedimento(procedimento);

        String message = "Procedimento de ID " + procedimento.getId() + " agendado para " + procedimento.getDataProcedimento() + " às " + procedimento.getHoraProcedimento();

        return new MessageResponse(procedimento.getId(), message);
    }

    public void agendarProcedimento(Procedimento novoProcedimento) {
        validarHorarioFuturo(novoProcedimento.getDataProcedimento(), novoProcedimento.getHoraProcedimento());

        Optional<Procedimento> conflito = encontrarPiorConflito(
                novoProcedimento.getDataProcedimento(),
                novoProcedimento.getHoraProcedimento(),
                novoProcedimento.getProcedimento(),
                novoProcedimento.getId()
        );

        if (conflito.isPresent()) {
            Procedimento antigo = conflito.get();

            boolean novoEhEmergencia = novoProcedimento.getGravidade().getPeso() >= PESO_EMERGENCIA;
            boolean antigoEhComum = antigo.getGravidade().getPeso() < PESO_EMERGENCIA;

            if (novoEhEmergencia && antigoEhComum) {
                System.out.println("Conflito! Emergência detectada. Realocando o agendamento antigo (ID: " + antigo.getId() + ")...");

                realocarParaProximoHorarioLivre(antigo);
                procedimentosRepository.save(novoProcedimento);
            } else {
                throw new RequestRejectedException(
                        "Horário indisponível. Já existe um procedimento de prioridade igual ou superior (Emergência) neste horário."
                );
            }
        } else {
            procedimentosRepository.save(novoProcedimento);
        }
    }

    // CORREÇÃO 2: Renomeado para deixar claro e adicionado SORTED
    private Optional<Procedimento> encontrarPiorConflito(LocalDate data, LocalTime hora, TipoExame tipoProcedimento, String idIgnorar) {
        List<Procedimento> agendados = procedimentosRepository.findAllByDataProcedimento(data);

        return agendados.stream()
                .filter(p -> !p.getId().equals(idIgnorar))
                .filter(p -> Math.abs(Duration.between(p.getHoraProcedimento(), hora).toMinutes()) < 60)
                .sorted((p1, p2) -> Integer.compare(p2.getGravidade().getPeso(), p1.getGravidade().getPeso()))
                .findFirst();
    }

    private void realocarParaProximoHorarioLivre(Procedimento procedimentoParaMover) {
        LocalDate dataTentativa = procedimentoParaMover.getDataProcedimento();
        LocalTime horaTentativa = procedimentoParaMover.getHoraProcedimento().plusHours(1);

        boolean vagaEncontrada = false;

        int tentativas = 0;
        while (!vagaEncontrada && tentativas < 24) {

            Optional<Procedimento> conflitoNesseNovoHorario = encontrarPiorConflito(
                    dataTentativa,
                    horaTentativa,
                    procedimentoParaMover.getProcedimento(),
                    procedimentoParaMover.getId()
            );

            if (conflitoNesseNovoHorario.isEmpty()) {
                procedimentoParaMover.setDataProcedimento(dataTentativa);
                procedimentoParaMover.setHoraProcedimento(horaTentativa);
                procedimentosRepository.save(procedimentoParaMover);
                vagaEncontrada = true;
                System.out.println("Procedimento realocado para: " + dataTentativa + " às " + horaTentativa);
            } else {
                horaTentativa = horaTentativa.plusHours(1);
                tentativas++;
            }
        }

        if (!vagaEncontrada) {
            throw new RequestRejectedException("Não foi possível realocar o agendamento anterior automaticamente. Agenda cheia.");
        }
    }

    private void validarHorarioFuturo(LocalDate data, LocalTime hora) {
        if (data.isBefore(LocalDate.now()) ||
                (data.equals(LocalDate.now()) && hora.isBefore(LocalTime.now()))) {
            throw new RequestRejectedException("Agende um horário futuro.");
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
}

