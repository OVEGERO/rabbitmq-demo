package org.example.rabbitmqdemo;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@EnableRabbit
@SpringBootApplication
public class IntegracionClientesApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntegracionClientesApplication.class, args);
    }
}

