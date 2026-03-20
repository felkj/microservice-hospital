package com.gft.ms_doenca_sintoma.domain.repository;

import com.gft.ms_doenca_sintoma.domain.model.Enum.TipoExame;
import com.gft.ms_doenca_sintoma.domain.model.Exame;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExameRepository extends JpaRepository<Exame, Long> {

    Optional<Exame> findByExame(TipoExame exame);

}
