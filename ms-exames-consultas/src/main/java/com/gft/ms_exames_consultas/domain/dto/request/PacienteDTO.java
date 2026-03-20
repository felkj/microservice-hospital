package com.gft.ms_exames_consultas.domain.dto.request;


import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import com.gft.ms_exames_consultas.config.MultiDateFormatDeserializer;
import com.gft.ms_exames_consultas.domain.model.Enum.Sexo;

import java.time.LocalDate;


public record PacienteDTO(
        String nome,
        String cpf,
        @JsonDeserialize(using = MultiDateFormatDeserializer.class)
        LocalDate dataNascimento,
        Sexo sexo

) {
}
