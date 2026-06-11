package com.example.Ej12.config;

import com.example.Ej12.entity.Application;
import com.example.Ej12.entity.Log;
import com.example.Ej12.enums.LogLevel;
import com.example.Ej12.repository.ApplicationRepository;
import com.example.Ej12.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final ApplicationRepository applicationRepository;
    private final LogRepository logRepository;

    @Bean
    public CommandLineRunner initializeData() {
        return args -> {
            // Crear una aplicación de ejemplo si no existe
            if (applicationRepository.findAll().isEmpty()) {
                Application app = Application.builder()
                        .name("LogHub Demo App")
                        .description("Aplicación de demostración para LogHub")
                        .responsibleEmail("demo@loghub.com")
                        .build();

                Application savedApp = applicationRepository.save(app);

                // Crear algunos logs de ejemplo
                Log log1 = Log.builder()
                        .message("Aplicación iniciada correctamente")
                        .logLevel(LogLevel.INFO)
                        .createdAt(LocalDateTime.now().minusHours(2))
                        .application(savedApp)
                        .build();

                Log log2 = Log.builder()
                        .message("Conexión a base de datos establecida")
                        .logLevel(LogLevel.INFO)
                        .createdAt(LocalDateTime.now().minusHours(1))
                        .application(savedApp)
                        .build();

                Log log3 = Log.builder()
                        .message("Advertencia: Uso de memoria en 85%")
                        .logLevel(LogLevel.WARNING)
                        .createdAt(LocalDateTime.now().minusMinutes(30))
                        .application(savedApp)
                        .build();

                logRepository.save(log1);
                logRepository.save(log2);
                logRepository.save(log3);

                System.out.println("✓ Datos de ejemplo inicializados correctamente");
                System.out.println("  Aplicación ID: " + savedApp.getId());
                System.out.println("  API Key: " + savedApp.getApiKey());
                System.out.println("  Accede a Swagger en: http://localhost:8080/swagger-ui.html");
            }
        };
    }
}
