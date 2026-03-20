package com.gft.ms_clinica.domain.service;

import com.gft.ms_clinica.domain.dto.request.MedicoDTO;
import com.gft.ms_clinica.domain.model.Medico;
import com.gft.ms_clinica.domain.repository.MedicoRepository;
import com.gft.ms_clinica.exceptions.ResourceNotFound;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicoService {

    @Autowired
    private MedicoRepository medicoRepository;


    public Medico findById(String id){
        return medicoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Medico com Id "+id+" não encontrado no banco de dados."));
    }

    public List<Medico> findAll(){
        return medicoRepository.findAll();
    }

    public Medico save(MedicoDTO dto){
        Medico medico = new Medico();
        if(dto.nome().isEmpty() && dto.especialidade() == null){
            throw new NullPointerException("Os campos não podem ser nulos.");
        }
        medico.setNomeMedico(dto.nome());
        medico.setEspecialidade(dto.especialidade());
        medicoRepository.save(medico);
        return medico;
    }

    public void updateMedicoCompleto(String id, MedicoDTO dto){
        Medico medico = findById(id);
        if(dto.nome().isEmpty() && dto.especialidade() == null){
            throw new NullPointerException("Os campos não podem ser nulos.");
        }
        medico.setNomeMedico(dto.nome());
        medico.setEspecialidade(dto.especialidade());
        medicoRepository.save(medico);
    }

    public void updateMedicoParcial(String id, MedicoDTO dto){
        Medico medico = findById(id);
        if(!dto.nome().isEmpty()){
            medico.setNomeMedico(dto.nome());
        }
        if(dto.especialidade() != null){
            medico.setEspecialidade(dto.especialidade());
        }
        if(dto.nome().isEmpty() && dto.especialidade() == null){
            throw new NullPointerException("Altere ao menos um dos campos.");
        }
        medicoRepository.save(medico);
    }
    public void deleteMedico(String id){
        Medico medico = findById(id);
        medicoRepository.delete(medico);
    }

}
