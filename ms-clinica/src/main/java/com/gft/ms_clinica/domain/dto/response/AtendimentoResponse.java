package com.gft.ms_clinica.domain.dto.response;

import com.gft.ms_clinica.domain.model.Enum.Gravidade;
import com.gft.ms_clinica.domain.model.Enum.TipoExame;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AtendimentoResponse{
        private Gravidade gravidade;
        private List<TipoExame> examesNecessarios;
        private List<Map<String, Integer>> possiveisSintomas;
        private String mensagem;
}
