package com.gft.ms_pacientes.domain.repository;

import com.gft.ms_pacientes.domain.model.Exame;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExameRepository extends JpaRepository<Exame, Long> {

    Exame findByIdExame(String idExame);

}
