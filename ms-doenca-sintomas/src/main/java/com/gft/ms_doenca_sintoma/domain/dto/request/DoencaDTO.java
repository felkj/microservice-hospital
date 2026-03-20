package com.gft.ms_doenca_sintoma.domain.dto.request;

import java.util.List;

public record DoencaDTO(String nome, List<ExameDTO> exames, List<SintomaDTO> sintomas) {
}
