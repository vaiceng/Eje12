package com.example.Ej12.dto;

import com.example.Ej12.enums.LogLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogResponse {

    private Long id;
    private String message;
    private LogLevel logLevel;
    private LocalDateTime createdAt;
    private UUID applicationId;
}
