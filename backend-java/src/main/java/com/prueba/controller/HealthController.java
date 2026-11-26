package com.prueba.controller;

import com.prueba.service.AlbaranService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    private final AlbaranService service;

    public HealthController(AlbaranService service) {
        this.service = service;
    }

    /** GET /health — comprueba que se abre conexión con el ERP. */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        if (service.health()) {
            return ResponseEntity.ok(Map.of("status", "ok"));
        }
        return ResponseEntity.status(503).body(Map.of("status", "error"));
    }
}
