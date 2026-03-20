package com.gft.ms_clinica.domain.dto.request;


import java.util.List;

public record DoencaDTO(Long id, String nome, List<ExameDTO> exames, List<SintomaDTO> sintomas) {
}
