package com.gft.ms_exames_consultas.consumer;

import com.gft.ms_exames_consultas.domain.dto.request.IdDTO;
import com.gft.ms_exames_consultas.domain.model.Consulta;
import com.gft.ms_exames_consultas.domain.model.Exame;
import com.gft.ms_exames_consultas.domain.repository.ConsultaRepository;
import com.gft.ms_exames_consultas.domain.repository.ExameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RabbitMQListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMQListener.class);

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private ExameRepository exameRepository;

    @RabbitListener(queues = "fila.agendamento")
    public void salvarConsultaOrExame(IdDTO dto, Message msg){
        String routingKey = msg.getMessageProperties().getReceivedRoutingKey();
        LOGGER.info("Routing Key Recebida: '{}'", routingKey);
        if(routingKey.contains("sendid")){
            LOGGER.info("Objeto recebido "+dto.id());
            if(dto.id().contains("CONS")){
                Optional<Consulta> consulta = consultaRepository.findByIdConsulta(dto.id());
                if(consulta.isEmpty()){
                    consulta.get().setIdConsulta(dto.id());
                    consultaRepository.save(consulta.get());
                }

            }
            if(dto.id().contains("EXAM")){
                Optional<Exame> exame = exameRepository.findByIdExame(dto.id());
                if(exame.isEmpty()){
                    exame.get().setIdExame(dto.id());
                    exameRepository.save(exame.get());
                }
            }

            if(!dto.id().contains("EXAM") && !dto.id().contains("CONS")){
                throw new IllegalArgumentException("Objeto não esperado");
            }
        }
        if(routingKey.contains("delete")){
            if(dto.id().contains("CONS")){
                Optional<Consulta> consulta = consultaRepository.findByIdConsulta(dto.id());
                if(consulta.isPresent()){
                    consultaRepository.delete(consulta.get());
                }
            }
            if(dto.id().contains("EXAM")){
                Optional<Exame> exame = exameRepository.findByIdExame(dto.id());
                if(exame.isPresent()){
                    exameRepository.delete(exame.get());
                }
            }
        }
    }

}
