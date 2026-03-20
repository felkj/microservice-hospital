package com.gft.ms_pacientes.domain.dto.request;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gft.ms_pacientes.config.MultiDateFormatDeserializer;
import com.gft.ms_pacientes.domain.model.Enum.Sexo;

import java.time.LocalDate;


public record PacienteDTO(
        String nome,
        String cpf,
        @JsonDeserialize(using = MultiDateFormatDeserializer.class)
        LocalDate dataNascimento,
        Sexo sexo
) {
}
