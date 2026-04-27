package org.example.rabbitmqdemo.publisher;

import org.example.rabbitmqdemo.config.RabbitConfig;
import org.example.rabbitmqdemo.dto.ClienteDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class ClienteEntradaPublisher {

    private static final Logger log = LoggerFactory.getLogger(ClienteEntradaPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public ClienteEntradaPublisher(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void publicar(ClienteDto cliente) {
        try {
            String clienteJson = objectMapper.writeValueAsString(cliente);
            rabbitTemplate.convertAndSend(
                    RabbitConfig.CLIENTES_EXCHANGE,
                    RabbitConfig.ROUTING_KEY_ENTRADA,
                    clienteJson
            );
            log.info("Cliente {} publicado en exchange {} con routing key {}",
                    cliente.getIdCliente(), RabbitConfig.CLIENTES_EXCHANGE, RabbitConfig.ROUTING_KEY_ENTRADA);
        } catch (JacksonException ex) {
            throw new IllegalArgumentException("No fue posible convertir el cliente a JSON", ex);
        }
    }
}


