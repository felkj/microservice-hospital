package com.gft.ms_c_cirurgico_lab_exames.controller;

import com.gft.ms_c_cirurgico_lab_exames.domain.dto.request.ProcedimentoCreateDTO;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.request.ProcedimentoMarcarDTO;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.response.MessageResponse;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Procedimento;
import com.gft.ms_c_cirurgico_lab_exames.domain.service.CentroCirurgicoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/procedimentos")
public class CentroCirurgicoController {

    @Autowired
    private CentroCirurgicoService centroCirurgicoService;

    @GetMapping("/{id}")
    public ResponseEntity<Procedimento> findById(@PathVariable String id){
        return ResponseEntity.ok().body(centroCirurgicoService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<Procedimento>> findAll(){
        return ResponseEntity.ok().body(centroCirurgicoService.findAll());
    }

    @PostMapping("/criar")
    @PreAuthorize("hasAnyRole('MEDICO','ADMIN')")
    public ResponseEntity<MessageResponse> criarProcedimento(@RequestBody ProcedimentoCreateDTO dto, HttpServletRequest request) throws IOException {
        MessageResponse procedimento = centroCirurgicoService.criarProcedimento(dto, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(procedimento);
    }

    @PostMapping("/marcar")
    @PreAuthorize("hasAnyRole('MEDICO','ADMIN','USER')")
    public ResponseEntity<MessageResponse> marcarProcedimento(@RequestBody ProcedimentoMarcarDTO dto, HttpServletRequest request) throws IOException {
        MessageResponse procedimento = centroCirurgicoService.marcarProcedimento(dto, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(procedimento);
    }

}
