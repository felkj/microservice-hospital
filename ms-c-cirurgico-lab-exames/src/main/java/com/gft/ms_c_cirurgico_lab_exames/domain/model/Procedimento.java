package com.gft.ms_c_cirurgico_lab_exames.domain.model;

import com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum.Gravidade;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum.TipoExame;
import com.gft.ms_c_cirurgico_lab_exames.domain.service.CustomIdGenerator;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Procedimento {

    @Id
    private String id;
    private String idPaciente;

    private LocalDate dataProcedimento;
    private LocalTime horaProcedimento;

    @Enumerated(EnumType.STRING)
    private TipoExame procedimento;

    @Enumerated(EnumType.STRING)
    private Gravidade gravidade;

    @PrePersist
    public void gerarId(){
        if(this.id == null || this.id.isEmpty()){
            this.id = CustomIdGenerator.gerarIdProc();
        }
    }

}
