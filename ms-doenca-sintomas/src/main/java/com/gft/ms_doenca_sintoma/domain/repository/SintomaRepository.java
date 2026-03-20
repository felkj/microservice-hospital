package com.gft.ms_doenca_sintoma.domain.repository;

import com.gft.ms_doenca_sintoma.domain.model.Sintoma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SintomaRepository extends JpaRepository<Sintoma, Long> {

    Optional<Sintoma> findByNome(String nome);
}
