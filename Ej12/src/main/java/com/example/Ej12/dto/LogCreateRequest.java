package com.example.Ej12.dto;

import com.example.Ej12.enums.LogLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogCreateRequest {

    @NotBlank(message = "El mensaje es requerido")
    private String message;

    @NotNull(message = "El nivel de log es requerido")
    private LogLevel logLevel;
}
