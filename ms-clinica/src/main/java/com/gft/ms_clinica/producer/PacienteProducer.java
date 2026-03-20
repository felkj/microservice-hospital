package com.gft.ms_clinica.producer;

import com.gft.ms_clinica.domain.dto.request.IdDTO;
import com.gft.ms_clinica.domain.dto.request.SendPacienteDTO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PacienteProducer {

    @Value("${rabbitmq.broker.exchange}")
    private String exchange;

    @Value("paciente.")
    private String pacienteRk;

    @Value("agendamento.")
    private String agendamentoRk;

    @Autowired
    RabbitTemplate rabbitTemplate;

    private static final Logger log = LoggerFactory.getLogger(PacienteProducer.class);

    public void sendIdToMsPacienteRelateOnList(SendPacienteDTO dto){
        log.info("Informações enviadas com sucesso ao serviço do pacientes.");
        rabbitTemplate.convertAndSend(exchange, pacienteRk+"relate", dto, msg ->{
            msg.getMessageProperties().getHeaders().remove("__TypeId__");
            return msg;
        });
    }
    public void sendIdToMsPacienteToDeleteConsulta(IdDTO dto){
        log.info("Informações enviadas com sucesso ao serviço do pacientes.");
        rabbitTemplate.convertAndSend(exchange, pacienteRk+"delete", dto, msg ->{
            msg.getMessageProperties().getHeaders().remove("__TypeId__");
            return msg;
        });
        rabbitTemplate.convertAndSend(exchange, agendamentoRk+"delete", dto, msg ->{
            msg.getMessageProperties().getHeaders().remove("__TypeId__");
            return msg;
        });
    }

    public void sendIdToAgendamentos(IdDTO dto){
        log.info("Informações enviadas com sucesso ao serviço do agendamento "+dto.id());
        rabbitTemplate.convertAndSend(exchange, agendamentoRk+"sendid", dto, msg ->{
            msg.getMessageProperties().getHeaders().remove("__TypeId__");
            return msg;
        });
    }



}
