package com.scoolfy.api.registry.infrastructure.web.controller;

import com.scoolfy.api.registry.application.command.RegisterStudentCommand;
import com.scoolfy.api.registry.application.dto.PageResponse;
import com.scoolfy.api.registry.application.dto.RegisteredStudentDto;
import com.scoolfy.api.registry.application.port.in.DeleteStudentIncoming;
import com.scoolfy.api.registry.application.port.in.GetAllStudentsIncoming;
import com.scoolfy.api.registry.application.port.in.GetStudentByIdIncoming;
import com.scoolfy.api.registry.application.port.in.RegisterStudentIncoming;
import com.scoolfy.api.registry.application.port.in.UpdateStudentIncoming;
import com.scoolfy.api.registry.domain.model.request.RegistryStudentRequest;
import com.scoolfy.api.registry.domain.model.request.RegistryStudentUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RequestMapping("/registry")
@RestController(value = "registryController")
public class RegistryController {

    private final RegisterStudentIncoming registerStudentIncoming;
    private final GetAllStudentsIncoming getAllStudentsIncoming;
    private final GetStudentByIdIncoming getStudentByIdIncoming;
    private final UpdateStudentIncoming updateStudentIncoming;
    private final DeleteStudentIncoming deleteStudentIncoming;

    @PostMapping(consumes = "application/json")
    public ResponseEntity<RegisteredStudentDto> registry(@Valid @RequestBody final RegistryStudentRequest request) {
        RegisterStudentCommand cmd = new RegisterStudentCommand(
                normalize(request.firstName()),
                normalize(request.secondName()),
                normalize(request.firstLastName()),
                normalize(request.secondLastName()),
                normalize(request.idStudent()),
                normalize(request.email()),
                normalize(request.phone()),
                normalize(request.grade()),
                normalize(request.group()),
                request.fingerprints()
        );

        RegisteredStudentDto result = registerStudentIncoming.registerStudent(cmd);

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping
    public ResponseEntity<PageResponse<RegistryStudentRequest>> getAll(
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "20") final int size,
            @RequestParam(required = false) final String search
    ) {
        return ResponseEntity.ok(getAllStudentsIncoming.getAll(page, size, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistryStudentRequest> getById(@PathVariable final Integer id) {
        return ResponseEntity.ok(getStudentByIdIncoming.getById(id));
    }

    @PutMapping(value = "/{id}", consumes = "application/json")
    public ResponseEntity<RegisteredStudentDto> update(
            @PathVariable final Integer id,
            @Valid @RequestBody final RegistryStudentUpdateRequest request
    ) {
        return ResponseEntity.ok(updateStudentIncoming.update(id, normalize(request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable final Integer id) {
        deleteStudentIncoming.delete(id);
        return ResponseEntity.noContent().build();
    }

    private String normalize(final String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    private RegistryStudentUpdateRequest normalize(final RegistryStudentUpdateRequest request) {
        return new RegistryStudentUpdateRequest(
                normalize(request.firstName()),
                normalize(request.secondName()),
                normalize(request.firstLastName()),
                normalize(request.secondLastName()),
                normalize(request.idStudent()),
                normalize(request.email()),
                normalize(request.phone()),
                normalize(request.grade()),
                normalize(request.group()),
                request.fingerprints()
        );
    }

}
