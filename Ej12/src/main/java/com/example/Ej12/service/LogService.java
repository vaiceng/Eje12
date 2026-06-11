package com.example.Ej12.service;

import com.example.Ej12.dto.LogCreateRequest;
import com.example.Ej12.dto.LogResponse;
import com.example.Ej12.entity.Application;
import com.example.Ej12.entity.Log;
import com.example.Ej12.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class LogService {

    private final LogRepository logRepository;

    public LogResponse createLog(LogCreateRequest request, Application application) {
        Log log = Log.builder()
                .message(request.getMessage())
                .logLevel(request.getLogLevel())
                .application(application)
                .build();

        Log savedLog = logRepository.save(log);
        return mapToResponse(savedLog);
    }

    @Transactional(readOnly = true)
    public List<LogResponse> getLogsByApplicationId(UUID applicationId) {
        return logRepository.findByApplicationId(applicationId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LogResponse> getLogsByApplicationIdAndDateRange(UUID applicationId, LocalDateTime from, LocalDateTime to) {
        return logRepository.findByApplicationIdAndDateRange(applicationId, from, to)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LogResponse getLogById(Long id) {
        Log log = logRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Log no encontrado: " + id));
        return mapToResponse(log);
    }

    private LogResponse mapToResponse(Log log) {
        return LogResponse.builder()
                .id(log.getId())
                .message(log.getMessage())
                .logLevel(log.getLogLevel())
                .createdAt(log.getCreatedAt())
                .applicationId(log.getApplication().getId())
                .build();
    }
}
