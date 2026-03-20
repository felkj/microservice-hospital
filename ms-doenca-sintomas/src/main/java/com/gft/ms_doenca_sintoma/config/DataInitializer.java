package com.gft.ms_doenca_sintoma.config;

import com.gft.ms_doenca_sintoma.domain.model.Doenca;
import com.gft.ms_doenca_sintoma.domain.model.Enum.DoencasPadrao;
import com.gft.ms_doenca_sintoma.domain.model.Enum.Gravidade;
import com.gft.ms_doenca_sintoma.domain.model.Enum.TipoExame;
import com.gft.ms_doenca_sintoma.domain.model.Exame;
import com.gft.ms_doenca_sintoma.domain.model.Sintoma;
import com.gft.ms_doenca_sintoma.domain.repository.DoencaRepository;
import com.gft.ms_doenca_sintoma.domain.repository.ExameRepository;
import com.gft.ms_doenca_sintoma.domain.repository.SintomaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final DoencaRepository doencaRepository;
    private final ExameRepository exameRepository;
    private final SintomaRepository sintomaRepository;


    @Override
    @Transactional
    public void run(String... args) {

        if (doencaRepository.count() > 0) {
            return;
        }


        Exame hemograma = salvarExame(TipoExame.HEMOGRAMA);
        Exame pcr = salvarExame(TipoExame.PCR);
        Exame urina = salvarExame(TipoExame.URINA);
        Exame raioX = salvarExame(TipoExame.RAIO_X);

        Exame tomografia = salvarExame(TipoExame.TOMOGRAFIA_COMPUTADORIZADA);
        Exame ressonancia = salvarExame(TipoExame.RESSONANCIA_MAGNETICA);
        Exame angiografia = salvarExame(TipoExame.ANGIOGRAFIA);


        Sintoma febre = salvarSintoma("Febre", Gravidade.NORMAL);
        Sintoma tosse = salvarSintoma("Tosse", Gravidade.BAIXA);
        Sintoma dorCabeca = salvarSintoma("Dor de cabeça", Gravidade.NORMAL);
        Sintoma dorPeito = salvarSintoma("Dor no peito", Gravidade.ALTA);
        Sintoma faltaAr = salvarSintoma("Falta de ar", Gravidade.EMERGENCIA);
        Sintoma perdaConsciencia = salvarSintoma("Perda de consciência", Gravidade.EMERGENCIA);


        Doenca gripe = new Doenca();
        gripe.setNome("Gripe");
        gripe.setSintomas(List.of(febre, tosse, dorCabeca));
        gripe.setExames(List.of(hemograma, pcr));
        doencaRepository.save(gripe);

        Doenca infeccaoUrinaria = new Doenca();
        infeccaoUrinaria.setNome("Infecção Urinária");
        infeccaoUrinaria.setSintomas(List.of(febre));
        infeccaoUrinaria.setExames(List.of(urina, hemograma));
        doencaRepository.save(infeccaoUrinaria);

        Doenca sinusite = new Doenca();
        sinusite.setNome("Sinusite");
        sinusite.setSintomas(List.of(dorCabeca));
        sinusite.setExames(List.of(raioX));
        doencaRepository.save(sinusite);

        Doenca bronquite = new Doenca();
        bronquite.setNome("Bronquite");
        bronquite.setSintomas(List.of(tosse, faltaAr));
        bronquite.setExames(List.of(raioX, hemograma));
        doencaRepository.save(bronquite);


        Doenca emboliaPulmonar = new Doenca();
        emboliaPulmonar.setNome("Embolia Pulmonar");
        emboliaPulmonar.setSintomas(List.of(
                faltaAr,
                dorPeito,
                perdaConsciencia
        ));
        emboliaPulmonar.setExames(List.of(
                tomografia,
                angiografia,
                ressonancia
        ));

        doencaRepository.save(emboliaPulmonar);
    }

    private Exame salvarExame(TipoExame tipo) {
        Exame exame = new Exame();
        exame.setExame(tipo);
        exame.setAltaComplexidade(tipo.isAltaComplexidade());
        return exameRepository.save(exame);
    }

    private Sintoma salvarSintoma(String nome, Gravidade gravidade) {
        Sintoma sintoma = new Sintoma();
        sintoma.setNome(nome);
        sintoma.setGravidade(gravidade);
        return sintomaRepository.save(sintoma);
    }
}
