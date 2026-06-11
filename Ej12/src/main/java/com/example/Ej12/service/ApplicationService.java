package com.example.Ej12.service;

import com.example.Ej12.dto.ApplicationCreateRequest;
import com.example.Ej12.dto.ApplicationResponse;
import com.example.Ej12.entity.Application;
import com.example.Ej12.exception.ApplicationNotFoundException;
import com.example.Ej12.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationResponse createApplication(ApplicationCreateRequest request) {
        Application application = Application.builder()
                .name(request.getName())
                .description(request.getDescription())
                .responsibleEmail(request.getResponsibleEmail())
                .build();

        Application savedApplication = applicationRepository.save(application);
        return mapToResponse(savedApplication);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(UUID id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Aplicación no encontrada: " + id));
        return mapToResponse(application);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationByApiKey(UUID apiKey) {
        Application application = applicationRepository.findByApiKey(apiKey)
                .orElseThrow(() -> new ApplicationNotFoundException("Aplicación no encontrada para la API Key proporcionada"));
        return mapToResponse(application);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getAllApplications() {
        return applicationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ApplicationResponse updateApplication(UUID id, ApplicationCreateRequest request) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Aplicación no encontrada: " + id));

        application.setName(request.getName());
        application.setDescription(request.getDescription());
        application.setResponsibleEmail(request.getResponsibleEmail());

        Application updatedApplication = applicationRepository.save(application);
        return mapToResponse(updatedApplication);
    }

    public void deleteApplication(UUID id) {
        if (!applicationRepository.existsById(id)) {
            throw new ApplicationNotFoundException("Aplicación no encontrada: " + id);
        }
        applicationRepository.deleteById(id);
    }

    private ApplicationResponse mapToResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .name(application.getName())
                .description(application.getDescription())
                .responsibleEmail(application.getResponsibleEmail())
                .apiKey(application.getApiKey())
                .build();
    }

    @Transactional(readOnly = true)
    public Application getApplicationEntity(UUID id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Aplicación no encontrada: " + id));
    }

    @Transactional(readOnly = true)
    public Application getApplicationEntityByApiKey(UUID apiKey) {
        return applicationRepository.findByApiKey(apiKey)
                .orElseThrow(() -> new ApplicationNotFoundException("Aplicación no encontrada para la API Key proporcionada"));
    }
}
