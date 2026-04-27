package org.example.rabbitmqdemo.router;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;

import org.example.rabbitmqdemo.config.RabbitConfig;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import tools.jackson.databind.ObjectMapper;

class ClienteRouterTests {

    private final RabbitTemplate rabbitTemplate = org.mockito.Mockito.mock(RabbitTemplate.class);
    private final ClienteRouter clienteRouter = new ClienteRouter(rabbitTemplate, new ObjectMapper());

    @Test
    void enrutaClienteDigitalAEmpresa123() throws Exception {
        String clienteJson = """
                {
                  "idCliente": "C001",
                  "identificacion": "0911111111",
                  "nombre": "Juan Perez",
                  "email": "juan@test.com",
                  "telefono": "0999999999",
                  "canalCompra": "DIGITAL"
                }
                """;

        clienteRouter.enrutarCliente(clienteJson);

        verify(rabbitTemplate).convertAndSend(
                RabbitConfig.CLIENTES_EXCHANGE,
                RabbitConfig.ROUTING_KEY_DIGITAL,
                clienteJson
        );
    }

    @Test
    void enrutaClientePresencialAEmpresaAbc() throws Exception {
        String clienteJson = """
                {
                  "idCliente": "C002",
                  "identificacion": "0922222222",
                  "nombre": "Maria Lopez",
                  "email": "maria@test.com",
                  "telefono": "0988888888",
                  "canalCompra": "PRESENCIAL"
                }
                """;

        clienteRouter.enrutarCliente(clienteJson);

        verify(rabbitTemplate).convertAndSend(
                RabbitConfig.CLIENTES_EXCHANGE,
                RabbitConfig.ROUTING_KEY_PRESENCIAL,
                clienteJson
        );
    }

    @Test
    void rechazaClienteSinCanalCompra() {
        String clienteJson = """
                {
                  "idCliente": "C003",
                  "identificacion": "0933333333",
                  "nombre": "Cliente Sin Canal",
                  "email": "cliente@test.com",
                  "telefono": "0977777777"
                }
                """;

        assertThrows(IllegalArgumentException.class, () -> clienteRouter.enrutarCliente(clienteJson));
    }
}

