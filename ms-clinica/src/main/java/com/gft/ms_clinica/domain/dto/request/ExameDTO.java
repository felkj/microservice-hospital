package com.gft.ms_clinica.domain.dto.request;

import com.gft.ms_clinica.domain.model.Enum.TipoExame;

public record ExameDTO(Long id, TipoExame exame) {
}
