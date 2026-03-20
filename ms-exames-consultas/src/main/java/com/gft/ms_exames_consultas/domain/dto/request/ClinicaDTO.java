package com.gft.ms_exames_consultas.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gft.ms_exames_consultas.domain.model.Enum.EspecialidadeMedica;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;


public record ClinicaDTO(
        @NotNull
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dataConsulta,

        @NotNull
        @JsonFormat(pattern = "HH:mm")
        LocalTime horaConsulta,
        EspecialidadeMedica especialidadeMedica
) {
}
