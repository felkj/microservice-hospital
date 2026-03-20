package com.gft.ms_exames_consultas.domain.repository;

import com.gft.ms_exames_consultas.domain.model.Exame;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExameRepository extends JpaRepository<Exame, Long> {

    Optional<Exame> findByIdExame(String idExame);

}
