package com.gft.ms_c_cirurgico_lab_exames.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {

    //region atributos
    @Value("${rabbitmq.broker.exchange}")
    private String exchange;

    @Value("${rabbitmq.clinica.queue}")
    private String clinicaQueue;

    @Value("${rabbitmq.clinica.rk}")
    private String clinicaRoutingKey;

    @Value("${rabbitmq.cirurgico-lab-exames.queue}")
    private String cirurgicoLabExamesQueue;

    @Value("${rabbitmq.cirurgico-lab-exames.rk}")
    private String cirurgicoLabExamesRoutingKey;

    @Value("${rabbitmq.agendamento.queue}")
    private String agendamentoQueue;

    @Value("${rabbitmq.agendamento.rk}")
    private String agendamentoRoutingKey;

    @Value("${rabbitmq.paciente.queue}")
    private String pacienteQueue;

    @Value("${rabbitmq.paciente.rk}")
    private String pacienteRoutingKey;
    //endregion

    //region Queues
    @Bean
    public Queue clinicaQueue(){
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", exchange + ".dlx");
        args.put("x-dead-letter-routing-key", "routing.key.dlq");
        return new Queue(clinicaQueue, true, false, false, args);
    }

    @Bean
    public Queue cirurgicoLabExamesQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", exchange + ".dlx");
        args.put("x-dead-letter-routing-key", "routing.key.dlq");
        return new Queue(cirurgicoLabExamesQueue, true, false, false, args);
    }

    @Bean
    public Queue agendamentoQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", exchange + ".dlx");
        args.put("x-dead-letter-routing-key", "routing.key.dlq");
        return new Queue(agendamentoQueue, true, false, false, args);
    }

    @Bean
    public Queue pacienteQueue(){
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", exchange + ".dlx");
        args.put("x-dead-letter-routing-key", "routing.key.dlq");
        return new Queue(pacienteQueue, true, false, false, args);
    }

    @Bean
    public Queue deadLetterQueueAgendamento() {
        return new Queue("agendamento.dlq");
    }
    @Bean
    public Queue deadLetterQueueClinica() {
        return new Queue("clinica.dlq");
    }
    @Bean
    public Queue deadLetterQueueCcirurgicoLabExames() {
        return new Queue("cclabex.dlq");
    }
    @Bean
    public Queue deadLetterQueuePaciente() {
        return new Queue("paciente.dlq");
    }
    //endregion

    //region Exchange e Bindings
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(exchange);
    }
    @Bean
    public TopicExchange exchangeDlx() {
        return new TopicExchange(exchange + ".dlx");
    }

    @Bean
    public Binding clinicaBinding() {
        return BindingBuilder.bind(clinicaQueue())
                .to(exchange())
                .with(clinicaRoutingKey);
    }

    @Bean
    public Binding cirurgicoLabExamesBinding() {
        return BindingBuilder.bind(cirurgicoLabExamesQueue())
                .to(exchange())
                .with(cirurgicoLabExamesRoutingKey);
    }
    @Bean
    public Binding agendamentoBinding() {
        return BindingBuilder.bind(agendamentoQueue())
                .to(exchange())
                .with(agendamentoRoutingKey);
    }
    @Bean
    public Binding pacienteBinding() {
        return BindingBuilder.bind(pacienteQueue())
                .to(exchange())
                .with(pacienteRoutingKey);
    }
    @Bean
    public Binding dlqBindingAgendamento() {
        return BindingBuilder.bind(deadLetterQueueAgendamento())
                .to(exchangeDlx())
                .with("routing.key.dlq");
    }
    @Bean
    public Binding dlqBindingClinica() {
        return BindingBuilder.bind(deadLetterQueueClinica())
                .to(exchangeDlx())
                .with("routing.key.dlq");
    }
    @Bean
    public Binding dlqBindingCcirurgicoLabExames() {
        return BindingBuilder.bind(deadLetterQueueCcirurgicoLabExames())
                .to(exchangeDlx())
                .with("routing.key.dlq");
    }
    @Bean
    public Binding dlqBindingPaciente() {
        return BindingBuilder.bind(deadLetterQueuePaciente())
                .to(exchangeDlx())
                .with("routing.key.dlq");
    }
    //endregion

    @Bean
    public MessageConverter jsonConverter(){
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory cf){
        RabbitTemplate rabbitTemplate = new RabbitTemplate(cf);
        return rabbitTemplate;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory cf,
            MessageConverter messageConverter
    ){
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();

        factory.setConnectionFactory(cf);
        factory.setMessageConverter(messageConverter);

        return factory;
    }

}