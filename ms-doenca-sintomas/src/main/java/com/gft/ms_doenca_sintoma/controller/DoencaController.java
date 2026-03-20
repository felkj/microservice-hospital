package com.gft.ms_doenca_sintoma.controller;


import com.gft.ms_doenca_sintoma.domain.dto.request.DoencaDTO;
import com.gft.ms_doenca_sintoma.domain.model.Doenca;
import com.gft.ms_doenca_sintoma.domain.service.SintomasDoencaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doencas")
public class DoencaController {

    @Autowired
    SintomasDoencaService sintomasDoencaService;

    @PreAuthorize("hasAnyRole('ADMIN', 'MEDICO')")
    @GetMapping("/{id}")
    public ResponseEntity<Doenca> findByIdDoenca(@PathVariable Long id){
        Doenca doenca = sintomasDoencaService.buscarDoencaPorId(id);
        return ResponseEntity.ok().body(doenca);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MEDICO')")
    @GetMapping("/busca/{nome}")
    public ResponseEntity<Doenca> findByNomeDoenca(@PathVariable String nome){
        return ResponseEntity.ok().body(sintomasDoencaService.buscarPorNome(nome));
    }

    @GetMapping
    public ResponseEntity<?> listDoencas(){
        return ResponseEntity.ok().body(sintomasDoencaService.listarDoencas());
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'MEDICO')")
    @PostMapping("/salvar")
    public ResponseEntity<Doenca> salvarDoenca(@RequestBody DoencaDTO dto){
        Doenca doenca = sintomasDoencaService.salvarDoenca(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(doenca);
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> deleteDoenca(@PathVariable Long id){
        sintomasDoencaService.deletarDoenca(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping("/atualizar/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Doenca> updateDoecaCompleta(@PathVariable Long id, @RequestBody DoencaDTO dto){
        Doenca doenca = sintomasDoencaService.atualizarDoencaCompleta(id , dto);
        return ResponseEntity.status(HttpStatus.OK).body(doenca);
    }

    @PatchMapping("/atualizar-parcial/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Doenca> updateDoecaParcial(@PathVariable Long id, @RequestBody DoencaDTO dto){
        Doenca doenca = sintomasDoencaService.atualizarDoencaParcial(id , dto);
        return ResponseEntity.status(HttpStatus.OK).body(doenca);
    }
}
