package com.gft.ms_c_cirurgico_lab_exames.domain.model;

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
@AllArgsConstructor
@NoArgsConstructor
public class Exame {

    @Id
    private String id;

    private String idPaciente;

    private LocalDate dataExame;
    private LocalTime horaExame;

    @Enumerated(EnumType.STRING)
    private TipoExame exame;

    @PrePersist
    public void gerarId(){
        if(this.id == null || this.id.isEmpty()){
            this.id = CustomIdGenerator.gerarIdExame();
        }
    }

}
