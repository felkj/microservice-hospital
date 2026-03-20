package com.gft.ms_pacientes.domain.repository;

import com.gft.ms_pacientes.domain.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    Consulta findByIdConsulta(String idConsulta);


}
