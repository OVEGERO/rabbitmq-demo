package org.example.rabbitmqdemo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
        classes = IntegracionClientesApplication.class,
        properties = {
                "spring.rabbitmq.listener.simple.auto-startup=false",
                "spring.rabbitmq.listener.direct.auto-startup=false"
        }
)
class RabbitmqdemoApplicationTests {

    @Test
    void contextLoads() {
    }

}
