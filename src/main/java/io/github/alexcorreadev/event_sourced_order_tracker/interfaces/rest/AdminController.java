package io.github.alexcorreadev.event_sourced_order_tracker.interfaces.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @PostMapping("/replay")
    public ResponseEntity<String> replay() {
        // Aqui você pode implementar a lógica de limpar as tabelas do Read Model
        // e reenviar os eventos do EventStoreDB para o OrderProjectionHandler.
        // Para o portfólio, um esqueleto com TODO já demonstra a intenção.
        return ResponseEntity.accepted().body("Replay agendado (não implementado no MVP)");
    }
}