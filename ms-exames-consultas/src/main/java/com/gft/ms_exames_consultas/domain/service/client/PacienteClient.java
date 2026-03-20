package com.gft.ms_exames_consultas.domain.service.client;

import com.gft.ms_exames_consultas.domain.dto.request.PacienteDTO;
import com.gft.ms_exames_consultas.domain.dto.response.PacienteResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@Component
@FeignClient(name = "paciente-client", url = "http://ms-pacientes:8086/api/pacientes")
public interface PacienteClient {

    @GetMapping("/buscar-por-cpf/{cpf}")
    PacienteResponse buscarPorCpf(@PathVariable String cpf, @RequestHeader("Authorization") String token);

    @PostMapping("/salvar")
    PacienteResponse salvarPaciente(@RequestBody PacienteDTO dto, @RequestHeader("Authorization") String token);

}
