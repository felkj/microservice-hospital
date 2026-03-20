package com.gft.ms_exames_consultas.domain.service;

import com.gft.ms_exames_consultas.domain.dto.request.ExameDTO;
import com.gft.ms_exames_consultas.domain.dto.request.SendPacienteDTO;
import com.gft.ms_exames_consultas.domain.dto.response.MessageResponse;
import com.gft.ms_exames_consultas.domain.dto.response.PacienteResponse;
import com.gft.ms_exames_consultas.domain.model.Exame;
import com.gft.ms_exames_consultas.domain.repository.ExameRepository;
import com.gft.ms_exames_consultas.domain.service.client.CCLabExameClient;
import com.gft.ms_exames_consultas.domain.service.client.PacienteClient;
import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.web.firewall.RequestRejectedException;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class CCLabExService {

    @Autowired
    private ExameRepository exameRepository;

    @Autowired
    private CCLabExameClient ccLabExameClient;

    @Autowired
    private PacienteClient pacienteClient;


    public Exame buscarExamePorId(Long id) {
        Exame exame = exameRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exame não encontrado com o ID: " + id));
        return exame;
    }

    public List<Exame> listarExames() {
        return exameRepository.findAll();
    }

    public PacienteResponse buscarPacientePorCpf(String cpf, HttpServletRequest request){
        String cpfFormatted = cpfFormatter(cpf);
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        PacienteResponse paciente = pacienteClient.buscarPorCpf(cpfFormatted, token);
        return paciente;
    }


    public MessageResponse salvarExame(ExameDTO dto, HttpServletRequest request) {
        String cpf = cpfFormatter(dto.paciente().cpf());
        String token = extractToken(request);
        MessageResponse messageResponse;
        try {
            messageResponse = ccLabExameClient.salvarExame(dto, token);
        } catch (FeignException.Conflict e) {
            throw new RequestRejectedException(
                    "Conflito ao agendar consulta na clínica: " + e.getMessage()
            );
        }

        Exame exame = new Exame();
        exame.setIdExame(messageResponse.idConsultaOrExame());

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
