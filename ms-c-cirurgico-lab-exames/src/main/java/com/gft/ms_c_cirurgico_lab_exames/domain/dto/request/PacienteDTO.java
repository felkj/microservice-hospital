package com.gft.ms_c_cirurgico_lab_exames.domain.dto.request;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gft.ms_c_cirurgico_lab_exames.config.MultiDateFormatDeserializer;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum.Sexo;

import java.time.LocalDate;

public record PacienteDTO(
        String nome,
        String cpf,
        @JsonDeserialize(using = MultiDateFormatDeserializer.class)
        LocalDate dataNascimento,
        Sexo sexo
) {
}
