package com.gft.ms_c_cirurgico_lab_exames.controller;

import com.gft.ms_c_cirurgico_lab_exames.domain.dto.request.ExameDTO;
import com.gft.ms_c_cirurgico_lab_exames.domain.dto.response.MessageResponse;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Exame;
import com.gft.ms_c_cirurgico_lab_exames.domain.service.LabExamesService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/exames")
public class LaboratorioDeExamesController {

    @Autowired
    private LabExamesService ccLabExamesService;


    @GetMapping("/{id}")
    public ResponseEntity<Exame> findByIdExame(@PathVariable String id){
        Exame exame = ccLabExamesService.findByIdExame(id);
        return ResponseEntity.status(HttpStatus.OK).body(exame);
    }

    @GetMapping
    public ResponseEntity<?> findAllExames(){
        return ResponseEntity.status(HttpStatus.OK).body(ccLabExamesService.findAll());
    }

    @PostMapping("/salvar")
    public ResponseEntity<MessageResponse> saveExame(@RequestBody ExameDTO dto, HttpServletRequest request) throws IOException {
        MessageResponse messageResponse = ccLabExamesService.salvarExame(dto, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(messageResponse);
    }
}
