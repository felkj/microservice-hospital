package com.gft.ms_c_cirurgico_lab_exames.domain.repository;

import com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum.TipoExame;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Exame;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ExameRepository extends JpaRepository<Exame, String> {

    @Query("""
    select e from Exame e
    where e.dataExame = :dataExame
      and e.exame = :exame
""")
    List<Exame> findAllByDataExameAndExame(LocalDate dataExame, TipoExame exame);

}
