package com.gft.ms_c_cirurgico_lab_exames.domain.service.client;

import com.gft.ms_c_cirurgico_lab_exames.domain.dto.request.PacienteDTO;
import feign.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

@Component
@FeignClient(name = "paciente-client", url = "http://ms-pacientes:8086/api/pacientes")
public interface PacienteClient {

    @GetMapping("/buscar-por-cpf/{cpf}")
    Response buscarPorCpf(@PathVariable String cpf, @RequestHeader("Authorization") String token);

    @PostMapping("/salvar")
    Response salvarPaciente(@RequestBody PacienteDTO dto, @RequestHeader("Authorization") String token);


}