package com.gft.ms_doenca_sintoma.domain.dto.request;

import com.gft.ms_doenca_sintoma.domain.model.Enum.Gravidade;

public record SintomaDTO(String nome, Gravidade gravidade) {
}
