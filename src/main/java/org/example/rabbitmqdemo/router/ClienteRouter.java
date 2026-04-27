package org.example.rabbitmqdemo.router;

import org.example.rabbitmqdemo.config.RabbitConfig;
import org.example.rabbitmqdemo.dto.CanalCompra;
import org.example.rabbitmqdemo.dto.ClienteDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class ClienteRouter {

    private static final Logger log = LoggerFactory.getLogger(ClienteRouter.class);

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public ClienteRouter(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_ENTRADA)
    public void enrutarCliente(String clienteJson) throws JacksonException {
        ClienteDto cliente = objectMapper.readValue(clienteJson, ClienteDto.class);
        String routingKeyDestino = resolverRoutingKey(cliente);

        rabbitTemplate.convertAndSend(
                RabbitConfig.CLIENTES_EXCHANGE,
                routingKeyDestino,
                clienteJson
        );

        log.info("Cliente {} con canal {} enrutado hacia exchange {} con routing key {}",
                cliente.getIdCliente(), cliente.getCanalCompra(), RabbitConfig.CLIENTES_EXCHANGE, routingKeyDestino);
    }

    private String resolverRoutingKey(ClienteDto cliente) {
        CanalCompra canalCompra = cliente.getCanalCompra();

        if (canalCompra == CanalCompra.DIGITAL) {
            return RabbitConfig.ROUTING_KEY_DIGITAL;
        }

        if (canalCompra == CanalCompra.PRESENCIAL) {
            return RabbitConfig.ROUTING_KEY_PRESENCIAL;
        }

        log.error("Canal de compra no valido para cliente {}: {}", cliente.getIdCliente(), canalCompra);
        throw new IllegalArgumentException("Canal de compra no valido: " + canalCompra);
    }
}


