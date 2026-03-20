package com.gft.ms_clinica.domain.dto.request;

import com.gft.ms_clinica.domain.model.Enum.Gravidade;

public record SintomaDTO(Long id, String nome, Gravidade gravidade) {
}
