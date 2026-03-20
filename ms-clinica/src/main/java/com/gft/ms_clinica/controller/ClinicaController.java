package com.gft.ms_clinica.controller;

import com.gft.ms_clinica.domain.dto.request.AtendimentoDTO;
import com.gft.ms_clinica.domain.dto.request.ChangeDateTimeDTO;
import com.gft.ms_clinica.domain.dto.request.ConsultaDTO;
import com.gft.ms_clinica.domain.dto.response.AtendimentoResponse;
import com.gft.ms_clinica.domain.dto.response.MessageResponse;
import com.gft.ms_clinica.domain.model.Consulta;
import com.gft.ms_clinica.domain.service.ClinicaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/clinica")
public class ClinicaController {

    @Autowired
    private ClinicaService clinicaService;

    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    @GetMapping("/{id}")
    public ResponseEntity<Consulta> findById(@PathVariable String id){
        Consulta consulta = clinicaService.buscarConsultaPorId(id);
        return ResponseEntity.ok(consulta);
    }
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    @GetMapping("/listar")
    public ResponseEntity<?> listConsultas() {
        return ResponseEntity.ok(clinicaService.listarConsultas());
    }
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO','USER')")
    @PostMapping("/consulta-save")
    public ResponseEntity<?> saveAgendamento(@RequestBody ConsultaDTO dto, HttpServletRequest request) throws IOException {
        if(dto == null){
            return ResponseEntity.badRequest().body("Dados da consulta não podem ser nulos");
        }
        return ResponseEntity.ok().body(clinicaService.salvarAgendamento(dto, request));
    }
    @PreAuthorize("hasAnyRole('USER','MEDICO','ADMIN')")
    @PostMapping("/realiza-consulta")
    public ResponseEntity<AtendimentoResponse> realizaConsulta(@RequestBody AtendimentoDTO dto, HttpServletRequest request) throws IOException {
        AtendimentoResponse atendimentoResponse = clinicaService.realizarConsulta(dto, request);
        return ResponseEntity.ok().body(atendimentoResponse);
    }
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    @PutMapping("/atualizar-data-hora/{id}")
    public ResponseEntity<MessageResponse> updateDateOrTimeComplete(@PathVariable String id, @RequestBody ChangeDateTimeDTO dto){
        MessageResponse consulta = clinicaService.alterarDataOuHoraAgendamentoCompleto(id, dto);
        return ResponseEntity.ok().body(consulta);
    }
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    @PatchMapping("/atualizar-data-hora/{id}")
    public ResponseEntity<MessageResponse> updateDateOrTimeParcial(@PathVariable String id, @RequestBody ChangeDateTimeDTO dto){
        MessageResponse consulta = clinicaService.alterarDataOuHoraAgendamentoParcial(id, dto);
        return ResponseEntity.ok().body(consulta);
    }
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    @DeleteMapping("/deletar/{id}")
    public ResponseEntity<Void> deleteConsulta(@PathVariable String id){
        clinicaService.deletarConsulta(id);
        return ResponseEntity.noContent().build();
    }

}
