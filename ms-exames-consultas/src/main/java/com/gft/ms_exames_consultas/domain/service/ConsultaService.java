package com.gft.ms_exames_consultas.domain.service;

import com.gft.ms_exames_consultas.domain.dto.request.ChangeDateTimeDTO;
import com.gft.ms_exames_consultas.domain.dto.request.ConsultaDTO;
import com.gft.ms_exames_consultas.domain.dto.response.MessageResponse;
import com.gft.ms_exames_consultas.domain.dto.response.PacienteResponse;
import com.gft.ms_exames_consultas.domain.model.Consulta;
import com.gft.ms_exames_consultas.domain.repository.ConsultaRepository;
import com.gft.ms_exames_consultas.domain.service.client.ClinicaClient;
import com.gft.ms_exames_consultas.domain.service.client.PacienteClient;
import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.web.firewall.RequestRejectedException;
import org.springframework.stereotype.Service;

import java.lang.module.ResolutionException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ConsultaService {

    @Autowired
    ConsultaRepository consultaRepository;

    @Autowired
    ClinicaClient clinicaClient;

    @Autowired
    PacienteClient pacienteClient;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public Consulta buscarConsultaPorId(Long id) {
       Consulta consulta = consultaRepository.findById(id)
                .orElseThrow(() -> new ResolutionException("Consulta não encontrada com o ID: " + id));
        return consulta;
    }

    public List<Consulta> listarConsultas() {
        return consultaRepository.findAll();
    }

    public PacienteResponse buscarPacientePorCpf(String cpf, HttpServletRequest request){
        String cpfFormatted = cpfFormatter(cpf);
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        PacienteResponse paciente = pacienteClient.buscarPorCpf(cpfFormatted, token);
        return paciente;
    }


    public MessageResponse salvarConsulta(ConsultaDTO dto, HttpServletRequest request) {
        String cpf = cpfFormatter(dto.paciente().cpf());
        String token = extractToken(request);
        MessageResponse messageResponse;
        try {
            messageResponse = clinicaClient.salvarAgendamentoClinica(dto, token);
        } catch (FeignException.Conflict e) {
            throw new RequestRejectedException(
                    "Conflito ao agendar consulta na clínica: " + e.getMessage()
            );
        }
        PacienteResponse pacienteResponse = pacienteClient.buscarPorCpf(cpf, token);


        Consulta consulta = new Consulta();
        consulta.setIdConsulta(messageResponse.idConsultaOrExame());

        consultaRepository.save(consulta);

        return messageResponse;

    }
    public MessageResponse alterarDataHoraConsultaCompleta(String id, ChangeDateTimeDTO dto, HttpServletRequest request){
        String token = extractToken(request);
        MessageResponse messageResponse;
        try {
            messageResponse = clinicaClient.atualizarDataHoraConsultaCompleta(id, dto, token);
        } catch (FeignException e) {
            throw new RequestRejectedException(
                    "Erro ao Reagendar consulta na clínica: " + e.getMessage()
            );
        }
        return messageResponse;
    }
    public MessageResponse alterarDataHoraConsultaParcial(String id, ChangeDateTimeDTO dto, HttpServletRequest request){
        String token = extractToken(request);
        MessageResponse messageResponse;
        try {
            messageResponse = clinicaClient.atualizarDataHoraConsultaParcial(id, dto, token);
        } catch (FeignException e) {
            throw new RequestRejectedException(
                    "Erro ao Reagendar consulta na clínica: " + e.getMessage()
            );
        }
        return messageResponse;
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
