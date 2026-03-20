package com.gft.ms_clinica.domain.service;

import com.gft.ms_clinica.domain.dto.request.AtendimentoDTO;
import com.gft.ms_clinica.domain.dto.request.DoencaDTO;
import com.gft.ms_clinica.domain.dto.request.ExameDTO;
import com.gft.ms_clinica.domain.dto.request.SintomaDTO;
import com.gft.ms_clinica.domain.dto.response.AtendimentoResponse;
import com.gft.ms_clinica.domain.model.Enum.Gravidade;
import com.gft.ms_clinica.domain.model.Enum.TipoExame;
import com.gft.ms_clinica.domain.service.client.DoencaSintomaClient;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.*;


@RequiredArgsConstructor
@Data
@Service
public class MotorDiagnostico {

    private List<DoencaDTO> doencas;


    private final DoencaSintomaClient doencaSintomaClient;

    public AtendimentoResponse sugerirDoencas(AtendimentoDTO dto, HttpServletRequest request){
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);

        Map<String, Integer> pontuacao = new HashMap<>();

        for (DoencaDTO doenca : doencas) {
            int score = 0;

            for (String sintomaUser : dto.sintomas()) {
                String normalizadoUser = normalizar(sintomaUser);

                boolean match = doenca.sintomas().stream()
                        .map(SintomaDTO::nome)
                        .map(this::normalizar)
                        .anyMatch(normalizadoUser::equals);

                if (match) score++;
            }

            if (score > 0) {
                pontuacao.put(doenca.nome(), score);
            }
        }

        if (pontuacao.isEmpty()) {
            throw new IllegalStateException("Nenhuma doença compatível encontrada.");
        }

        List<Map.Entry<String, Integer>> top3 = pontuacao.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .toList();

        Map.Entry<String, Integer> maior = top3.get(0);

        String nomeDoenca = maior.getKey();

        DoencaDTO doencaDTO = doencaSintomaClient.buscarNome(nomeDoenca, token);

        double media = doencaDTO.sintomas().stream()
                .mapToInt(s -> s.gravidade().getPeso())
                .average()
                .orElse(0);

        Gravidade gravidadeFinal = Gravidade.fromMedia(media);

        List<TipoExame> examesNecessarios = new ArrayList<>();
        List<ExameDTO> exames =
                Optional.ofNullable(doencaDTO.exames())
                        .orElse(List.of());

        for (ExameDTO exameDTO : exames) {
                examesNecessarios.add(exameDTO.exame());
        }
        List<Map<String, Integer>> doencasSugeridas = top3.stream()
                .map(e -> Map.of(e.getKey(), e.getValue()))
                .toList();

        return new AtendimentoResponse(
                gravidadeFinal,
                examesNecessarios,
                doencasSugeridas,
                ""
        );
    }
    public String normalizar(String texto) {
        if (texto == null) return null;
        String n = Normalizer.normalize(texto, Normalizer.Form.NFD);
        n = n.replaceAll("\\p{M}", "");
        return n.toLowerCase().trim();
    }
}
