package com.gft.ms_clinica.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.gft.ms_clinica.domain.model.Enum.EspecialidadeMedica;
import com.gft.ms_clinica.domain.service.CustomIdGenerator;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Medico {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String crm;
    private String nomeMedico;
    private EspecialidadeMedica especialidade;

    @OneToMany(mappedBy = "medico")
    @JsonIgnore
    private List<Consulta> consultas;

    @PrePersist
    public void gerarId(){
        if(this.crm == null || this.crm.isEmpty()){
            this.crm = CustomIdGenerator.gerarCrmMedico();
        }
    }
}
