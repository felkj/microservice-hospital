package com.gft.ms_clinica.domain.dto.request;


import com.gft.ms_clinica.domain.model.Enum.Gravidade;
import com.gft.ms_clinica.domain.model.Enum.TipoExame;

public record ProcedimentoCreateDTO(
        String cpfPaciente,
        TipoExame procedimento,
        Gravidade gravidadePaciente
) {
}
