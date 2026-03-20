package com.gft.ms_exames_consultas.domain.service.client;

import com.gft.ms_exames_consultas.domain.dto.request.ChangeDateTimeDTO;
import com.gft.ms_exames_consultas.domain.dto.request.ConsultaDTO;
import com.gft.ms_exames_consultas.domain.dto.response.MessageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@Component
@FeignClient(name = "clinica-client", url = "http://ms-clinica:8083/api/clinica")
public interface ClinicaClient {

    @PostMapping("/consulta-save")
    MessageResponse salvarAgendamentoClinica(@RequestBody ConsultaDTO consultaDTO, @RequestHeader("Authorization") String token);

    @PutMapping("/atualizar-data-hora/{id}")
    MessageResponse atualizarDataHoraConsultaCompleta(
            @PathVariable("id") String id,
            @RequestBody ChangeDateTimeDTO dto,
            @RequestHeader("Authorization") String token
    );

    @PatchMapping("/atualizar-data-hora/{id}")
    MessageResponse atualizarDataHoraConsultaParcial(
            @PathVariable("id") String id,
            @RequestBody ChangeDateTimeDTO dto,
            @RequestHeader("Authorization") String token
    );
}
