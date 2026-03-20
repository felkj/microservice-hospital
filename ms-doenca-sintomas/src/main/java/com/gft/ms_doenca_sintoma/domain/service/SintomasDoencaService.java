package com.gft.ms_doenca_sintoma.domain.service;


import com.gft.ms_doenca_sintoma.domain.dto.request.DoencaDTO;
import com.gft.ms_doenca_sintoma.domain.dto.request.ExameDTO;
import com.gft.ms_doenca_sintoma.domain.dto.request.SintomaDTO;
import com.gft.ms_doenca_sintoma.domain.model.Doenca;
import com.gft.ms_doenca_sintoma.domain.model.Exame;
import com.gft.ms_doenca_sintoma.domain.model.Sintoma;
import com.gft.ms_doenca_sintoma.domain.repository.DoencaRepository;
import com.gft.ms_doenca_sintoma.domain.repository.ExameRepository;
import com.gft.ms_doenca_sintoma.domain.repository.SintomaRepository;
import com.gft.ms_doenca_sintoma.exceptions.ResourceAlreadyExists;
import com.gft.ms_doenca_sintoma.exceptions.ResourceNotFound;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;


@Service
public class SintomasDoencaService {

    @Autowired
    private DoencaRepository doencaRepository;

    @Autowired
    private SintomaRepository sintomaRepository;

    @Autowired
    private ExameRepository exameRepository;



    public Doenca buscarDoencaPorId(Long id){
        return doencaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Doença não existe na base de dados."));
    }

    public List<Doenca> listarDoencas(){
        return doencaRepository.findAll();
    }

    public Doenca buscarPorNome(String nome){
        Doenca doenca = doencaRepository.findByNome(nome);
        if(doenca == null){
            throw new ResourceNotFound("Doença não encontrada com nome "+ nome);
        }
        return doenca;
    }

    @Transactional
    public Doenca salvarDoenca(DoencaDTO dto){
        Doenca doencaExistente = doencaRepository.findByNome(dto.nome());
        List<Exame> novosExames = processarExames(dto.exames());
        List<Sintoma> novosSintomas = processarSintomas(dto.sintomas());

        if (doencaExistente != null) {
            if (isConteudoIdentico(doencaExistente, novosExames, novosSintomas)) {
                throw new ResourceAlreadyExists("Doença idêntica (com mesmos exames e sintomas) já existe.");
            }
            doencaExistente.setExames(novosExames);
            doencaExistente.setSintomas(novosSintomas);
            return doencaRepository.save(doencaExistente);
        }
        Doenca novaDoenca = new Doenca();
        novaDoenca.setNome(dto.nome());
        novaDoenca.setExames(novosExames);
        novaDoenca.setSintomas(novosSintomas);

        return doencaRepository.save(novaDoenca);
    }
    private boolean isConteudoIdentico(Doenca existente, List<Exame> novosExames, List<Sintoma> novosSintomas) {
        boolean examesIguais = new HashSet<>(existente.getExames()).equals(new HashSet<>(novosExames));
        boolean sintomasIguais = new HashSet<>(existente.getSintomas()).equals(new HashSet<>(novosSintomas));

        return examesIguais && sintomasIguais;
    }
    private List<Exame> processarExames(List<ExameDTO> examesDto) {
        if (examesDto == null) return new ArrayList<>();

        List<Exame> listaFinal = new ArrayList<>();

        for (ExameDTO dto : examesDto) {

            Optional<Exame> exameExistente = exameRepository.findByExame(dto.exame());

            if (exameExistente.isPresent()) {
                exameExistente.get().setAltaComplexidade(exameExistente.get().isAltaComplexidade());
                listaFinal.add(exameExistente.get());
            } else {
                Exame novoExame = new Exame();
                novoExame.setExame(dto.exame());
                novoExame.setAltaComplexidade(dto.exame().isAltaComplexidade());

                listaFinal.add(novoExame);
            }
        }
        return listaFinal;
    }
    private List<Sintoma> processarSintomas(List<SintomaDTO> sintomasDto) {
        if (sintomasDto == null) return new ArrayList<>();

        List<Sintoma> listaFinal = new ArrayList<>();

        for (SintomaDTO dto : sintomasDto) {

            Optional<Sintoma> sintomaExistente = sintomaRepository.findByNome(dto.nome());

            if (sintomaExistente.isPresent()) {

                listaFinal.add(sintomaExistente.get());
            } else {
                Sintoma novoSintoma = new Sintoma();
                novoSintoma.setNome(dto.nome());

                novoSintoma.setGravidade(dto.gravidade());

                listaFinal.add(novoSintoma);
            }
        }
        return listaFinal;
    }

    @Transactional
    public Doenca atualizarDoencaCompleta(Long id, DoencaDTO dto) {
        Doenca doencaAlvo = doencaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Doença não encontrada com id: " + id));

        if (!doencaAlvo.getNome().equalsIgnoreCase(dto.nome()) &&
                doencaRepository.existsByNome(dto.nome())) {
            throw new ResourceAlreadyExists("Já existe outra doença cadastrada com o nome: " + dto.nome());
        }
        doencaAlvo.setNome(dto.nome());

        doencaAlvo.setExames(processarExames(dto.exames()));
        doencaAlvo.setSintomas(processarSintomas(dto.sintomas()));

        return doencaRepository.save(doencaAlvo);
    }
    @Transactional
    public Doenca atualizarDoencaParcial(Long id, DoencaDTO dto) {
        Doenca doencaAlvo = doencaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Doença não encontrada com id: " + id));
        if (dto.nome() != null && !dto.nome().isBlank()) {
            if (!doencaAlvo.getNome().equalsIgnoreCase(dto.nome()) &&
                    doencaRepository.existsByNome(dto.nome())) {
                throw new ResourceAlreadyExists("Já existe outra doença com este nome.");
            }
            doencaAlvo.setNome(dto.nome());
        }

        if (dto.exames() != null) {
            doencaAlvo.setExames(processarExames(dto.exames()));
        }
        if (dto.sintomas() != null) {
            doencaAlvo.setSintomas(processarSintomas(dto.sintomas()));
        }

        return doencaRepository.save(doencaAlvo);
    }

    public Doenca deletarDoenca(Long id){
        Doenca doenca = buscarDoencaPorId(id);
        doencaRepository.delete(doenca);
        return doenca;
    }

}
