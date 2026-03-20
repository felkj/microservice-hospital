package com.gft.ms_pacientes.mapper;

import com.gft.ms_pacientes.domain.dto.request.PacienteDTO;
import com.gft.ms_pacientes.domain.model.Paciente;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PacienteMapper {

    @Mapping(target = "consultas", ignore = true)
    @Mapping(target = "exames", ignore = true)
    @Mapping(
            target = "dataNascimento",
            source = "dataNascimento",
            dateFormat = "dd/MM/yyyy"
    )
    Paciente toEntity(PacienteDTO dto);

}
