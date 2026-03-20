package com.gft.ms_pacientes.controller;

import com.gft.ms_pacientes.controller.Impl.PacienteControllerImpl;
import com.gft.ms_pacientes.domain.dto.request.PacienteDTO;
import com.gft.ms_pacientes.domain.model.Paciente;
import com.gft.ms_pacientes.domain.service.PacienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/pacientes")
public class PacienteController implements PacienteControllerImpl {

    @Autowired
    PacienteService pacienteService;

    @GetMapping("/buscar-por-id/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','MEDICO')")
    public ResponseEntity<Paciente> buscarPorId(@PathVariable String id){
        return ResponseEntity.ok().body(pacienteService.buscarPorId(id));
    }

    @GetMapping("/buscar-por-cpf/{cpf}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','MEDICO')")
    public ResponseEntity<?> buscarPorCpf(@PathVariable String cpf){
        Optional<Paciente> paciente = pacienteService.buscarPorCpf(cpf);
        return ResponseEntity.ok().body(paciente);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER','MEDICO')")
    public ResponseEntity<?> listarTodos(){
        return ResponseEntity.ok().body(pacienteService.listarTodos());
    }

    @PostMapping("/salvar")
    @PreAuthorize("hasAnyRole('ADMIN','MEDICO')")
    public ResponseEntity<Paciente> salvarPaciente(@RequestBody PacienteDTO dto){
        return ResponseEntity.ok().body(pacienteService.salvarPaciente(dto));
    }

    @PatchMapping("/atualizar-parcial/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Paciente> updatePacienteParcial(@PathVariable String id, @RequestBody PacienteDTO dto){
        Paciente paciente = pacienteService.atualizarPacienteParcial(id, dto);
        return ResponseEntity.ok().body(paciente);
    }
    @PutMapping("/atualizar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Paciente> updatePacienteCompleto(@PathVariable String id, @RequestBody PacienteDTO dto){
        Paciente paciente = pacienteService.atualizarPacienteCompleto(id, dto);
        return ResponseEntity.ok().body(paciente);
    }
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> deletePaciente(@PathVariable String id){
        pacienteService.deletarPaciente(id);
        return ResponseEntity.noContent().build();
    }


}
