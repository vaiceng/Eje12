package com.example.Ej12.controller;

import com.example.Ej12.dto.ApplicationCreateRequest;
import com.example.Ej12.dto.ApplicationResponse;
import com.example.Ej12.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Gestión de aplicaciones registradas en LogHub")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    @Operation(summary = "Crear una nueva aplicación", description = "Registra una nueva aplicación en el sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Aplicación creada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de validación inválidos")
    })
    public ResponseEntity<ApplicationResponse> createApplication(@Valid @RequestBody ApplicationCreateRequest request) {
        ApplicationResponse response = applicationService.createApplication(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener aplicación por ID", description = "Recupera los detalles de una aplicación específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Aplicación encontrada"),
        @ApiResponse(responseCode = "404", description = "Aplicación no encontrada")
    })
    public ResponseEntity<ApplicationResponse> getApplicationById(@PathVariable UUID id) {
        ApplicationResponse response = applicationService.getApplicationById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Listar todas las aplicaciones", description = "Obtiene una lista de todas las aplicaciones registradas")
    @ApiResponse(responseCode = "200", description = "Lista de aplicaciones")
    public ResponseEntity<List<ApplicationResponse>> getAllApplications() {
        List<ApplicationResponse> response = applicationService.getAllApplications();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar aplicación", description = "Actualiza los datos de una aplicación existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Aplicación actualizada"),
        @ApiResponse(responseCode = "404", description = "Aplicación no encontrada"),
        @ApiResponse(responseCode = "400", description = "Datos de validación inválidos")
    })
    public ResponseEntity<ApplicationResponse> updateApplication(
            @PathVariable UUID id,
            @Valid @RequestBody ApplicationCreateRequest request) {
        ApplicationResponse response = applicationService.updateApplication(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar aplicación", description = "Elimina una aplicación del sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Aplicación eliminada"),
        @ApiResponse(responseCode = "404", description = "Aplicación no encontrada")
    })
    public ResponseEntity<Void> deleteApplication(@PathVariable UUID id) {
        applicationService.deleteApplication(id);
        return ResponseEntity.noContent().build();
    }
}
