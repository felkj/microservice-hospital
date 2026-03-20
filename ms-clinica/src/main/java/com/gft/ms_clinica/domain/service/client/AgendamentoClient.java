package com.gft.ms_clinica.domain.service.client;

import com.gft.ms_clinica.domain.dto.request.ConsultaDTO;
import com.gft.ms_clinica.domain.dto.request.IdDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@Component
@FeignClient(name = "clinica-client", url = "http://ms-consulta:8084/api/consulta")
public interface AgendamentoClient {

    @PostMapping("/salvar")
    IdDTO salvarAgendamentoConsulta(@RequestBody ConsultaDTO dto, @RequestHeader("Authorization") String token);

    @GetMapping("/buscar/{cpf}")
    IdDTO buscarPacientePorCpf(@PathVariable String cpf, @RequestHeader("Authorization") String token);

}
