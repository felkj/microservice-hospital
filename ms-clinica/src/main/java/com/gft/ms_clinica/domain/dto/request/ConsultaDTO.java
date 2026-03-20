package com.gft.ms_clinica.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gft.ms_clinica.config.MultiDateFormatDeserializer;
import com.gft.ms_clinica.domain.model.Enum.EspecialidadeMedica;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record ConsultaDTO(
        PacienteDTO paciente,
        @NotNull
        @JsonDeserialize(using = MultiDateFormatDeserializer.class)
        LocalDate dataConsulta,

        @NotNull
        @JsonFormat(pattern = "HH:mm", shape = JsonFormat.Shape.STRING)
        @Schema(type = "string", pattern = "HH:mm", example = "14:30")
        LocalTime horaConsulta,
        EspecialidadeMedica especialidadeMedica
) {
}
