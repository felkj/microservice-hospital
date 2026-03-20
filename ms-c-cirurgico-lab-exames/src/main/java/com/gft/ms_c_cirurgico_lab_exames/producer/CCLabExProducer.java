package com.gft.ms_c_cirurgico_lab_exames.producer;

import com.gft.ms_c_cirurgico_lab_exames.domain.dto.request.SendPacienteDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CCLabExProducer {

    @Value("${rabbitmq.broker.exchange}")
    private String exchange;

    @Value("paciente.")
    private String pacienteRk;

    private static final Logger log = LoggerFactory.getLogger(CCLabExProducer.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendExamToPaciente(SendPacienteDTO dto){
        log.info("Id enviado para paciente com sucesso");
        rabbitTemplate.convertAndSend(exchange, pacienteRk+"relate", msg ->{
            msg.getMessageProperties().getHeaders().remove("__TypeId__");
            return msg;
        });
    }
}
