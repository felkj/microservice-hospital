package com.gft.ms_exames_consultas.controller;

import com.gft.ms_exames_consultas.domain.dto.request.ExameDTO;
import com.gft.ms_exames_consultas.domain.dto.response.MessageResponse;
import com.gft.ms_exames_consultas.domain.model.Exame;
import com.gft.ms_exames_consultas.domain.service.CCLabExService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exames")
public class CCLabExController {

    @Autowired
    private CCLabExService ccLabExService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    public ResponseEntity<Exame> buscarPorId(@PathVariable Long id){
        Exame exame = ccLabExService.buscarExamePorId(id);
        return ResponseEntity.ok(exame);
    }

    @GetMapping("/listar")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    public ResponseEntity<List<Exame>> listarConsultas() {
        return ResponseEntity.ok(ccLabExService.listarExames());
    }

    @PostMapping("/salvar")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO','USER')")
    public ResponseEntity<MessageResponse> salvarExame(@RequestBody ExameDTO dto, HttpServletRequest request){
        MessageResponse exame = ccLabExService.salvarExame(dto, request);
        return ResponseEntity.ok(exame);
    }
}
