package com.gft.ms_exames_consultas.controller;

import com.gft.ms_exames_consultas.domain.dto.request.ChangeDateTimeDTO;
import com.gft.ms_exames_consultas.domain.dto.request.ConsultaDTO;
import com.gft.ms_exames_consultas.domain.dto.response.MessageResponse;
import com.gft.ms_exames_consultas.domain.dto.response.PacienteResponse;
import com.gft.ms_exames_consultas.domain.model.Consulta;
import com.gft.ms_exames_consultas.domain.service.ConsultaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consulta")
public class ConsultaController {

    @Autowired
    ConsultaService consultaService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    public ResponseEntity<Consulta> buscarPorId(@PathVariable Long id){
        Consulta consulta = consultaService.buscarConsultaPorId(id);
        return ResponseEntity.ok(consulta);
    }

    @GetMapping("/listar")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    public ResponseEntity<List<Consulta>> listConsultas() {
        return ResponseEntity.ok(consultaService.listarConsultas());
    }

    @GetMapping("/buscar/{cpf}")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO','USER')")
    public ResponseEntity<?> findByCpf(@PathVariable String cpf, HttpServletRequest request){
        PacienteResponse paciente = consultaService.buscarPacientePorCpf(cpf, request);

        return ResponseEntity.ok().body(paciente);
    }

    @PostMapping("/salvar")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO','USER')")
    public ResponseEntity<MessageResponse> saveConsulta(@RequestBody ConsultaDTO dto, HttpServletRequest request){
        System.out.println(dto);
        MessageResponse consulta = consultaService.salvarConsulta(dto, request);
        return ResponseEntity.ok(consulta);
    }

    @PutMapping("/atualizar-data-hora/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    public ResponseEntity<MessageResponse> updateDateTimeComplete(@PathVariable String id, @RequestBody ChangeDateTimeDTO dto, HttpServletRequest request){
        MessageResponse consultaUpdate = consultaService.alterarDataHoraConsultaCompleta(id, dto, request);
        return ResponseEntity.ok().body(consultaUpdate);
    }
    @PatchMapping("/atualizar-data-hora/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    public ResponseEntity<MessageResponse> updateDateTimeParcial(@PathVariable String id, @RequestBody ChangeDateTimeDTO dto, HttpServletRequest request){
        MessageResponse consultaUpdate = consultaService.alterarDataHoraConsultaParcial(id, dto, request);
        return ResponseEntity.ok().body(consultaUpdate);
    }

}
