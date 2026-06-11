package com.example.Ej12.controller;

import com.example.Ej12.dto.LogCreateRequest;
import com.example.Ej12.dto.LogResponse;
import com.example.Ej12.entity.Application;
import com.example.Ej12.service.ApplicationService;
import com.example.Ej12.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
@Tag(name = "Logs", description = "Gestión de logs de aplicaciones")
public class LogController {

    private final LogService logService;
    private final ApplicationService applicationService;

    @PostMapping
    @Operation(summary = "Registrar un nuevo log", description = "Crea un nuevo registro de log para una aplicación identificada por su API Key")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Log registrado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de validación inválidos"),
        @ApiResponse(responseCode = "401", description = "API Key inválida o no proporcionada"),
        @ApiResponse(responseCode = "404", description = "Aplicación no encontrada")
    })
    public ResponseEntity<LogResponse> createLog(
            @Valid @RequestBody LogCreateRequest request,
            HttpServletRequest httpRequest) {

        String apiKeyHeader = httpRequest.getHeader("X-API-KEY");
        UUID apiKey = UUID.fromString(apiKeyHeader);

        Application application = applicationService.getApplicationEntityByApiKey(apiKey);
        LogResponse response = logService.createLog(request, application);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/application/{applicationId}")
    @Operation(summary = "Obtener logs de una aplicación", description = "Recupera todos los logs registrados para una aplicación específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Logs encontrados"),
        @ApiResponse(responseCode = "404", description = "Aplicación no encontrada")
    })
    public ResponseEntity<List<LogResponse>> getLogsByApplicationId(@PathVariable UUID applicationId) {
        applicationService.getApplicationById(applicationId);
        List<LogResponse> response = logService.getLogsByApplicationId(applicationId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/application/{applicationId}/range")
    @Operation(summary = "Obtener logs en un rango de fechas", description = "Recupera los logs de una aplicación dentro de un rango de fechas especificado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Logs encontrados"),
        @ApiResponse(responseCode = "404", description = "Aplicación no encontrada"),
        @ApiResponse(responseCode = "400", description = "Parámetros de fecha inválidos")
    })
    public ResponseEntity<List<LogResponse>> getLogsByApplicationIdAndDateRange(
            @PathVariable UUID applicationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        applicationService.getApplicationById(applicationId);
        List<LogResponse> response = logService.getLogsByApplicationIdAndDateRange(applicationId, from, to);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener log por ID", description = "Recupera un log específico por su identificador")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Log encontrado"),
        @ApiResponse(responseCode = "404", description = "Log no encontrado")
    })
    public ResponseEntity<LogResponse> getLogById(@PathVariable Long id) {
        LogResponse response = logService.getLogById(id);
        return ResponseEntity.ok(response);
    }
}
