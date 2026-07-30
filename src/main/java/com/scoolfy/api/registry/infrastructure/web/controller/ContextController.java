package com.scoolfy.api.registry.infrastructure.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Expone configuracion operativa que el frontend necesita al iniciar sesion.
 */
@RestController
@RequestMapping("/context")
public class ContextController {

    private final Integer defaultCampusId;

    public ContextController(@Value("${scoolfy.registry.default-campus-id}") final Integer defaultCampusId) {
        this.defaultCampusId = defaultCampusId;
    }

    @GetMapping("/current")
    public ResponseEntity<Map<String, Object>> current() {
        return ResponseEntity.ok(Map.of("campusId", defaultCampusId));
    }
}
