package com.gft.ms_clinica.domain.dto.request;

import com.gft.ms_clinica.domain.model.Enum.EspecialidadeMedica;

public record MedicoDTO(
        String nome,
        EspecialidadeMedica especialidade
) {
}
