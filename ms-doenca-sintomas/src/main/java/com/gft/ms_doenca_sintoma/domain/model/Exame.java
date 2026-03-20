package com.gft.ms_doenca_sintoma.domain.model;

import com.gft.ms_doenca_sintoma.domain.model.Enum.TipoExame;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Exame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private TipoExame exame;
    private boolean isAltaComplexidade;

}
