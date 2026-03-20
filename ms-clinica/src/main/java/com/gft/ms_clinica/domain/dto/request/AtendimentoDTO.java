package com.gft.ms_clinica.domain.dto.request;

import java.util.List;

public record AtendimentoDTO(String cpf, String idConsulta, List<String> sintomas) {
}
