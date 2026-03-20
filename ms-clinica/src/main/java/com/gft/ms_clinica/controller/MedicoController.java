package com.gft.ms_clinica.controller;

import com.gft.ms_clinica.domain.dto.request.MedicoDTO;
import com.gft.ms_clinica.domain.model.Medico;
import com.gft.ms_clinica.domain.service.MedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicos")
public class MedicoController {

    @Autowired
    private MedicoService medicoService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    public ResponseEntity<Medico> findById(@PathVariable String id){
        return ResponseEntity.ok().body(medicoService.findById(id));
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    public ResponseEntity<List<Medico>> findAll(){
        return ResponseEntity.ok().body(medicoService.findAll());
    }
    @PostMapping("/salvar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Medico> saveMedico(@RequestBody MedicoDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(medicoService.save(dto));
    }
    @PutMapping("/atualizar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateMedicoCompleto(@PathVariable String id, @RequestBody MedicoDTO dto){
        medicoService.updateMedicoCompleto(id, dto);
        return ResponseEntity.ok().build();
    }
    @PatchMapping("/atualizar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateMedicoParcial(@PathVariable String id, @RequestBody MedicoDTO dto){
        medicoService.updateMedicoParcial(id, dto);
        return ResponseEntity.ok().build();
    }
    @DeleteMapping("/deletar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMedico(@PathVariable String id){
        medicoService.deleteMedico(id);
        return ResponseEntity.noContent().build();
    }

}
