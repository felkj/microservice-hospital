package com.gft.ms_exames_consultas.domain.dto.response;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gft.ms_exames_consultas.config.MultiDateFormatDeserializer;
import com.gft.ms_exames_consultas.domain.model.Enum.Sexo;

import java.time.LocalDate;
import java.util.List;

public record PacienteResponse(
        String id,
        String nome,
        String cpf,
        @JsonDeserialize(using = MultiDateFormatDeserializer.class)
        LocalDate dataNascimento,
        Sexo sexo,
        List<ConsultaResponse> consultas,
        List<ExameResponse> exames
) {
}
