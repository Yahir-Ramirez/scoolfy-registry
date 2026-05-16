package com.scoolfy.api.registry.infrastructure.web.controller;

import com.scoolfy.api.registry.application.port.in.GetCatalogIncoming;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Catalogos de referencia que el frontend consume al cargar.
 */
@RestController
@RequestMapping("/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final GetCatalogIncoming getCatalogIncoming;

    @GetMapping("/grades")
    public ResponseEntity<List<String>> getGrades() {
        return ResponseEntity.ok(getCatalogIncoming.getGrades());
    }

    @GetMapping("/groups")
    public ResponseEntity<List<String>> getGroups() {
        return ResponseEntity.ok(getCatalogIncoming.getGroups());
    }
}
