package com.gft.ms_exames_consultas.domain.dto.request;

public record SendPacienteDTO(
        String idPaciente,
        String idExameOrConsulta
) {
}
