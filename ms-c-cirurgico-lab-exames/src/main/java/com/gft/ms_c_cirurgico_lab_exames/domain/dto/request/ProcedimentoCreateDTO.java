package com.gft.ms_c_cirurgico_lab_exames.domain.dto.request;

import com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum.Gravidade;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum.TipoExame;

public record ProcedimentoCreateDTO(
        String cpfPaciente,
        TipoExame procedimento,
        Gravidade gravidadePaciente
) {
}
