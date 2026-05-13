package com.scoolfy.api.registry.access.infrastructure.web.controller;

import com.scoolfy.api.registry.access.application.port.in.AccessCheckInIncoming;
import com.scoolfy.api.registry.access.domain.model.request.AccessCheckInRequest;
import com.scoolfy.api.registry.access.domain.model.response.AccessCheckInResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/access")
@RequiredArgsConstructor
public class AccessController {

    private final AccessCheckInIncoming accessCheckInIncoming;

    @PostMapping(value = "/check-in", consumes = "application/json")
    public ResponseEntity<AccessCheckInResponse> checkIn(@Valid @RequestBody final AccessCheckInRequest request) {
        return ResponseEntity.ok(accessCheckInIncoming.checkIn(request));
    }
}
