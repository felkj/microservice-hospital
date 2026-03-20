package com.gft.ms_clinica.domain.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.gft.ms_clinica.domain.model.Enum.EspecialidadeMedica;
import com.gft.ms_clinica.domain.service.CustomIdGenerator;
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
public class Consulta {

    @Id
    private String id;
    
    private String idPaciente;

    private LocalDate dataConsulta;
    private LocalTime horaConsulta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medico_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Medico medico;

    @PrePersist
    public void gerarId(){
        if(this.id == null || this.id.isEmpty()){
            this.id = CustomIdGenerator.gerarIdConsulta();
        }
    }

}
