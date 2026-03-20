package com.gft.ms_clinica.domain.repository;

import com.gft.ms_clinica.domain.model.Consulta;
import com.gft.ms_clinica.domain.model.Enum.EspecialidadeMedica;
import com.gft.ms_clinica.domain.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, String> {


    @Query("""
    select c from Consulta c
    where c.dataConsulta = :dataConsulta
      and c.medico = :medico
""")
    List<Consulta> findAllByDataConsultaAndMedico(LocalDate dataConsulta, Medico medico);


}
