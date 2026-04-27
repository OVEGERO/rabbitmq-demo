package org.example.rabbitmqdemo.consumer;

import org.example.rabbitmqdemo.config.RabbitConfig;
import org.example.rabbitmqdemo.dto.ClienteDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class Empresa123Consumer {

    private static final Logger log = LoggerFactory.getLogger(Empresa123Consumer.class);

    private final ObjectMapper objectMapper;

    public Empresa123Consumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_EMPRESA_123_DIGITAL)
    public void recibirClienteDigital(String clienteJson) throws JacksonException {
        ClienteDto cliente = objectMapper.readValue(clienteJson, ClienteDto.class);
        log.info("Empresa 123 recibio un cliente digital: idCliente={}, nombre={}, email={}",
                cliente.getIdCliente(), cliente.getNombre(), cliente.getEmail());
    }
}


