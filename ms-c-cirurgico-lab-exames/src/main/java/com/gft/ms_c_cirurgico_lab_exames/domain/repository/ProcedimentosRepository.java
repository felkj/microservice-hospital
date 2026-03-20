package com.gft.ms_c_cirurgico_lab_exames.domain.repository;

import com.gft.ms_c_cirurgico_lab_exames.domain.model.Enum.TipoExame;
import com.gft.ms_c_cirurgico_lab_exames.domain.model.Procedimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ProcedimentosRepository extends JpaRepository<Procedimento, String> {

    Procedimento findByIdPaciente(String idPaciente);

    List<Procedimento> findAllByDataProcedimento(LocalDate dataProcedimento);
}
