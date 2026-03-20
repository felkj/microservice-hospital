package com.gft.ms_clinica.config;

import com.gft.ms_clinica.domain.model.Enum.EspecialidadeMedica;
import com.gft.ms_clinica.domain.model.Medico;
import com.gft.ms_clinica.domain.repository.MedicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private MedicoRepository medicoRepository;

    @Override
    public void run(String... args) throws Exception {
        if(medicoRepository.count() == 0){
            for(EspecialidadeMedica esp : EspecialidadeMedica.values()){
                Medico medico = new Medico();

                medico.setNomeMedico(esp.getNomeMedico());
                medico.setEspecialidade(esp);

                medicoRepository.save(medico);
            }
        }
    }
}
