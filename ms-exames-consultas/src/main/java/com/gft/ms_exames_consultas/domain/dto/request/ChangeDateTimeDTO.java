package com.gft.ms_exames_consultas.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gft.ms_exames_consultas.config.MultiDateFormatDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalTime;

public record ChangeDateTimeDTO(
        @JsonDeserialize(using = MultiDateFormatDeserializer.class)
        LocalDate dataConsulta,
        @JsonFormat(pattern = "HH:mm", shape = JsonFormat.Shape.STRING)
        @Schema(type = "string", pattern = "HH:mm", example = "14:30")
        LocalTime horaConsulta
) {
}
