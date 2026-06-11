package com.example.Ej12.security;

import com.example.Ej12.exception.InvalidApiKeyException;
import com.example.Ej12.repository.ApplicationRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ApiKeyFilter extends OncePerRequestFilter {

    private final ApplicationRepository applicationRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI();

        // Solo validar en el endpoint de registrar logs
        if (requestPath.contains("/api/logs") && request.getMethod().equals("POST")) {
            String apiKey = request.getHeader("X-API-KEY");

            if (apiKey == null || apiKey.isEmpty()) {
                throw new InvalidApiKeyException("La cabecera X-API-KEY es requerida");
            }

            try {
                UUID apiKeyUUID = UUID.fromString(apiKey);
                applicationRepository.findByApiKey(apiKeyUUID)
                        .orElseThrow(() -> new InvalidApiKeyException("API Key inválida o no registrada"));
            } catch (IllegalArgumentException ex) {
                throw new InvalidApiKeyException("El formato de la API Key es inválido");
            }
        }

        filterChain.doFilter(request, response);
    }
}
