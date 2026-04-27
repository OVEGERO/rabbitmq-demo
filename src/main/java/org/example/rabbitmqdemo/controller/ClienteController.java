package org.example.rabbitmqdemo.controller;

import java.util.Map;

import jakarta.validation.Valid;
import org.example.rabbitmqdemo.dto.ClienteDto;
import org.example.rabbitmqdemo.publisher.ClienteEntradaPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/xyz/clientes")
public class ClienteController {

    private final ClienteEntradaPublisher clienteEntradaPublisher;

    public ClienteController(ClienteEntradaPublisher clienteEntradaPublisher) {
        this.clienteEntradaPublisher = clienteEntradaPublisher;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> recibirCliente(@Valid @RequestBody ClienteDto cliente) {
        clienteEntradaPublisher.publicar(cliente);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of(
                        "estado", "ACEPTADO",
                        "mensaje", "Cliente recibido para integracion asincrona",
                        "idCliente", cliente.getIdCliente()
                ));
    }
}

