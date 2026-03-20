package com.gft.ms_pacientes.domain.dto.request;

public record SendPacienteDTO(
        String idPaciente,
        String idExameOrConsulta
) {
}
