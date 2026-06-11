package com.example.Ej12.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationCreateRequest {

    @NotBlank(message = "El nombre de la aplicación es requerido")
    private String name;

    @NotBlank(message = "La descripción es requerida")
    private String description;

    @NotBlank(message = "El email responsable es requerido")
    @Email(message = "El email debe ser válido")
    private String responsibleEmail;
}
