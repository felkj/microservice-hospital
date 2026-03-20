package com.gft.ms_doenca_sintoma.domain.repository;


import com.gft.ms_doenca_sintoma.domain.model.Doenca;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoencaRepository extends JpaRepository<Doenca, Long> {

    Doenca findByNome(String nome);


    boolean existsByNome(String nome);



}
