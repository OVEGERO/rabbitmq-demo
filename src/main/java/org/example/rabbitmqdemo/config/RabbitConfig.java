package org.example.rabbitmqdemo.config;

import java.util.Map;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String CLIENTES_EXCHANGE = "clientes.exchange";
    public static final String CLIENTES_DLX = "clientes.dlx";

    public static final String QUEUE_ENTRADA = "xyz.clientes.entrada.queue";
    public static final String QUEUE_EMPRESA_123_DIGITAL = "empresa123.clientes.digital.queue";
    public static final String QUEUE_EMPRESA_ABC_PRESENCIAL = "empresaabc.clientes.presencial.queue";
    public static final String QUEUE_CLIENTES_ERROR = "clientes.error.dlq";

    public static final String ROUTING_KEY_ENTRADA = "clientes.entrada";
    public static final String ROUTING_KEY_DIGITAL = "clientes.digital";
    public static final String ROUTING_KEY_PRESENCIAL = "clientes.presencial";
    public static final String ROUTING_KEY_ERROR = "clientes.error";

    @Bean
    public DirectExchange clientesExchange() {
        return new DirectExchange(CLIENTES_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange clientesDeadLetterExchange() {
        return new DirectExchange(CLIENTES_DLX, true, false);
    }

    @Bean
    public Queue clientesEntradaQueue() {
        return new Queue(QUEUE_ENTRADA, true, false, false, deadLetterArguments());
    }

    @Bean
    public Queue empresa123ClientesDigitalQueue() {
        return new Queue(QUEUE_EMPRESA_123_DIGITAL, true, false, false, deadLetterArguments());
    }

    @Bean
    public Queue empresaAbcClientesPresencialQueue() {
        return new Queue(QUEUE_EMPRESA_ABC_PRESENCIAL, true, false, false, deadLetterArguments());
    }

    @Bean
    public Queue clientesErrorDlq() {
        return new Queue(QUEUE_CLIENTES_ERROR, true);
    }

    @Bean
    public Binding clientesEntradaBinding(Queue clientesEntradaQueue, DirectExchange clientesExchange) {
        return BindingBuilder.bind(clientesEntradaQueue)
                .to(clientesExchange)
                .with(ROUTING_KEY_ENTRADA);
    }

    @Bean
    public Binding empresa123ClientesDigitalBinding(Queue empresa123ClientesDigitalQueue, DirectExchange clientesExchange) {
        return BindingBuilder.bind(empresa123ClientesDigitalQueue)
                .to(clientesExchange)
                .with(ROUTING_KEY_DIGITAL);
    }

    @Bean
    public Binding empresaAbcClientesPresencialBinding(Queue empresaAbcClientesPresencialQueue, DirectExchange clientesExchange) {
        return BindingBuilder.bind(empresaAbcClientesPresencialQueue)
                .to(clientesExchange)
                .with(ROUTING_KEY_PRESENCIAL);
    }

    @Bean
    public Binding clientesErrorDlqBinding(Queue clientesErrorDlq, DirectExchange clientesDeadLetterExchange) {
        return BindingBuilder.bind(clientesErrorDlq)
                .to(clientesDeadLetterExchange)
                .with(ROUTING_KEY_ERROR);
    }

    private Map<String, Object> deadLetterArguments() {
        return Map.of(
                "x-dead-letter-exchange", CLIENTES_DLX,
                "x-dead-letter-routing-key", ROUTING_KEY_ERROR
        );
    }
}

