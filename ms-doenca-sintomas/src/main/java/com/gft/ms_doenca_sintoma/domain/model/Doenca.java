package com.gft.ms_doenca_sintoma.domain.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Doenca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;


    @JsonManagedReference
    @ManyToMany(cascade =  CascadeType.MERGE)
    @JoinTable(
            name = "doenca_exame",
            joinColumns = @JoinColumn(name = "doenca_id"),
            inverseJoinColumns = @JoinColumn(name = "exame_id")
    )
    private List<Exame> exames;

    @ManyToMany(cascade =  CascadeType.MERGE)
    @JoinTable(
            name = "doenca_sintoma",
            joinColumns = @JoinColumn(name = "doenca_id"),
            inverseJoinColumns = @JoinColumn(name = "sintoma_id")
    )
    private List<Sintoma> sintomas;

}
