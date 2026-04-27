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
public class EmpresaAbcConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmpresaAbcConsumer.class);

    private final ObjectMapper objectMapper;

    public EmpresaAbcConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_EMPRESA_ABC_PRESENCIAL)
    public void recibirClientePresencial(String clienteJson) throws JacksonException {
        ClienteDto cliente = objectMapper.readValue(clienteJson, ClienteDto.class);
        log.info("Empresa ABC recibio un cliente presencial: idCliente={}, nombre={}, email={}",
                cliente.getIdCliente(), cliente.getNombre(), cliente.getEmail());
    }
}


