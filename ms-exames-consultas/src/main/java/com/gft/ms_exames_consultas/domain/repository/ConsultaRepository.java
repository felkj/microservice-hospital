package com.gft.ms_exames_consultas.domain.repository;

import com.gft.ms_exames_consultas.domain.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    Optional<Consulta> findByIdConsulta(String idConsulta);


}
