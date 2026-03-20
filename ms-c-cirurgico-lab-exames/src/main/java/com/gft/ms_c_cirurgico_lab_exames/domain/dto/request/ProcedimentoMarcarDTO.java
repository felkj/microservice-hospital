package com.gft.ms_c_cirurgico_lab_exames.domain.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.gft.ms_c_cirurgico_lab_exames.config.MultiDateFormatDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalTime;

public record ProcedimentoMarcarDTO(
        String cpf,
        String idProcedimento,
        @JsonDeserialize(using = MultiDateFormatDeserializer.class)
        LocalDate dataProcedimento,
        @JsonFormat(pattern = "HH:mm", shape = JsonFormat.Shape.STRING)
        @Schema(type = "string", pattern = "HH:mm", example = "14:30")
        LocalTime horaProcedimento
) {
}
