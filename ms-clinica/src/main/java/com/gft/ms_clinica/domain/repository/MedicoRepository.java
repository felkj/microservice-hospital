package com.gft.ms_clinica.domain.repository;

import com.gft.ms_clinica.domain.model.Enum.EspecialidadeMedica;
import com.gft.ms_clinica.domain.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicoRepository extends JpaRepository<Medico, String> {

    List<Medico> findAllByEspecialidade(EspecialidadeMedica especialidade);

}
