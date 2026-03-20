package com.gft.ms_pacientes.consumer;

import com.gft.ms_pacientes.domain.dto.request.IdDTO;
import com.gft.ms_pacientes.domain.dto.request.SendPacienteDTO;
import com.gft.ms_pacientes.domain.model.Consulta;
import com.gft.ms_pacientes.domain.model.Exame;
import com.gft.ms_pacientes.domain.model.Paciente;
import com.gft.ms_pacientes.domain.repository.ConsultaRepository;
import com.gft.ms_pacientes.domain.repository.ExameRepository;
import com.gft.ms_pacientes.domain.repository.PacienteRepository;
import com.gft.ms_pacientes.exceptions.ResourceAlreadyExists;
import com.gft.ms_pacientes.exceptions.ResourceNotFound;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PacienteConsumer {

    private static final Logger log = LoggerFactory.getLogger(PacienteConsumer.class);

    @Autowired
    PacienteRepository pacienteRepository;

    @Autowired
    ConsultaRepository consultaRepository;

    @Autowired
    ExameRepository exameRepository;


    @RabbitListener(queues = "fila.paciente")
    public void setIdExameOrConsultaOnTheList(SendPacienteDTO dto, Message msg) {
        String routingKey = msg.getMessageProperties().getReceivedRoutingKey();

        if (routingKey != null && routingKey.contains("relate")) {

            // Busca o Paciente
            Paciente paciente = pacienteRepository.findById(dto.idPaciente())
                    .orElseThrow(() -> new ResourceNotFound("Paciente não encontrado id: " + dto.idPaciente()));

            if (paciente.getConsultas() == null) paciente.setConsultas(new ArrayList<>());
            if (paciente.getExames() == null) paciente.setExames(new ArrayList<>());

            if (dto.idExameOrConsulta().startsWith("CONS")) {

                Consulta consultaAlvo = consultaRepository.findByIdConsulta(dto.idExameOrConsulta());

                if (consultaAlvo == null) {
                    consultaAlvo = new Consulta();
                    consultaAlvo.setIdConsulta(dto.idExameOrConsulta());

                    consultaRepository.save(consultaAlvo);
                }

                boolean jaVinculado = paciente.getConsultas().stream()
                        .anyMatch(c -> c.getIdConsulta().equals(dto.idExameOrConsulta()));

                if (!jaVinculado) {
                    paciente.getConsultas().add(consultaAlvo);
                    pacienteRepository.save(paciente); // O Cascade cuida do relacionamento
                    log.info("Consulta {} VINCULADA ao paciente {}", dto.idExameOrConsulta(), paciente.getNome());
                } else {
                    log.warn("Consulta {} já estava vinculada a este paciente. Nada a fazer.", dto.idExameOrConsulta());
                }
            }

            if (dto.idExameOrConsulta().startsWith("EXAM")) {

                Exame exameAlvo = exameRepository.findByIdExame(dto.idExameOrConsulta());

                if (exameAlvo == null) {
                    exameAlvo = new Exame();
                    exameAlvo.setIdExame(dto.idExameOrConsulta());

                    exameRepository.save(exameAlvo);
                }

                boolean jaVinculado = paciente.getExames().stream()
                        .anyMatch(e -> e.getIdExame().equals(dto.idExameOrConsulta()));

                if (!jaVinculado) {
                    paciente.getExames().add(exameAlvo);
                    pacienteRepository.save(paciente);
                    log.info("Exame {} VINCULADO ao paciente {}", dto.idExameOrConsulta(), paciente.getNome());
                } else {
                    log.warn("Exame {} já estava vinculado a este paciente. Nada a fazer.", dto.idExameOrConsulta());
                }
            }
        }
    }
    @RabbitListener(queues = "fila.paciente")
    public void setIdExameOrConsultaForDelete(IdDTO dto, Message msg) {
        String routingKey = msg.getMessageProperties().getReceivedRoutingKey();

        if (routingKey != null && routingKey.contains("delete")) {
            if(dto.id().contains("CONS")){
                Consulta consulta = consultaRepository.findByIdConsulta(dto.id());
                if(consulta != null){
                    consultaRepository.delete(consulta);
                }
            }
            if(dto.id().contains("EXAM")){
                Exame exame = exameRepository.findByIdExame(dto.id());
                if(exame != null){
                    exameRepository.delete(exame);
                }
            }
        }
    }

}
