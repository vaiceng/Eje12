# LogHub - Sistema de Gestión Centralizado de Logs

## Descripción
LogHub es un sistema de gestión centralizado de logs para múltiples aplicaciones. Permite que diferentes aplicaciones registren eventos de log (INFO, WARNING, ERROR, CRITICAL) de forma segura mediante una API REST protegida con API Keys.

## Arquitectura
El proyecto implementa una arquitectura multicapa estándar:

```
com.example.Ej12/
├── enums/              # Enumeraciones (LogLevel)
├── entity/             # Entidades JPA (Application, Log)
├── dto/                # Data Transfer Objects (requests/responses)
├── repository/         # Repositorios de acceso a datos
├── service/            # Lógica de negocio
├── controller/         # Controladores REST
├── security/           # Configuración de seguridad y filtros
└── exception/          # Manejo de excepciones
```

## Tecnologías
- **Java 21**
- **Spring Boot 3.0.6**
- **Spring Data JPA**
- **Spring Security**
- **H2 Database** (en memoria para desarrollo)
- **Lombok**
- **Springdoc OpenAPI 3.0** (Swagger)

## Requisitos
- Java 21+
- Maven 3.6+

## Instalación y Ejecución

### 1. Compilar el proyecto
```bash
mvn clean install
```

### 2. Ejecutar la aplicación
```bash
mvn spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`

## Acceso a Swagger UI
Una vez que la aplicación esté ejecutándose, puedes acceder a la documentación de Swagger en:
```
http://localhost:8080/swagger-ui.html
```

También puedes acceder a los docs en formato JSON:
```
http://localhost:8080/v3/api-docs
```

## Ejemplo de Uso

### 1. Crear una Aplicación

**Request:**
```bash
curl -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Mi Aplicación",
    "description": "Una aplicación de prueba",
    "responsibleEmail": "admin@miapp.com"
  }'
```

**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "Mi Aplicación",
  "description": "Una aplicación de prueba",
  "responsibleEmail": "admin@miapp.com",
  "apiKey": "f47ac10b-58cc-4372-a567-0e02b2c3d479"
}
```

Guarda el `apiKey` - lo necesitarás para registrar logs.

### 2. Registrar un Log

**Request:**
```bash
curl -X POST http://localhost:8080/api/logs \
  -H "Content-Type: application/json" \
  -H "X-API-KEY: f47ac10b-58cc-4372-a567-0e02b2c3d479" \
  -d '{
    "message": "Aplicación iniciada correctamente",
    "logLevel": "INFO"
  }'
```

**Response (201 Created):**
```json
{
  "id": 1,
  "message": "Aplicación iniciada correctamente",
  "logLevel": "INFO",
  "createdAt": "2024-06-11T10:30:00",
  "applicationId": "550e8400-e29b-41d4-a716-446655440000"
}
```

### 3. Obtener Logs de una Aplicación

**Request:**
```bash
curl http://localhost:8080/api/logs/application/550e8400-e29b-41d4-a716-446655440000
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "message": "Aplicación iniciada correctamente",
    "logLevel": "INFO",
    "createdAt": "2024-06-11T10:30:00",
    "applicationId": "550e8400-e29b-41d4-a716-446655440000"
  }
]
```

### 4. Obtener Logs en un Rango de Fechas

**Request:**
```bash
curl "http://localhost:8080/api/logs/application/550e8400-e29b-41d4-a716-446655440000/range?from=2024-06-11T00:00:00&to=2024-06-11T23:59:59"
```

### 5. Obtener Todas las Aplicaciones

**Request:**
```bash
curl http://localhost:8080/api/applications
```

### 6. Obtener Aplicación por ID

**Request:**
```bash
curl http://localhost:8080/api/applications/550e8400-e29b-41d4-a716-446655440000
```

### 7. Actualizar Aplicación

**Request:**
```bash
curl -X PUT http://localhost:8080/api/applications/550e8400-e29b-41d4-a716-446655440000 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Aplicación Actualizada",
    "description": "Nueva descripción",
    "responsibleEmail": "newadmin@miapp.com"
  }'
```

### 8. Eliminar Aplicación

**Request:**
```bash
curl -X DELETE http://localhost:8080/api/applications/550e8400-e29b-41d4-a716-446655440000
```

## Niveles de Log
Los logs pueden registrarse con los siguientes niveles:
- `INFO` - Información general
- `WARNING` - Advertencias
- `ERROR` - Errores
- `CRITICAL` - Errores críticos

## Manejo de Errores (RFC 9457)

La API utiliza el estándar RFC 9457 (Problem Details) para reportar errores. Los códigos de estado HTTP más comunes son:

- **200 OK** - Solicitud exitosa
- **201 Created** - Recurso creado exitosamente
- **204 No Content** - Recurso eliminado exitosamente
- **400 Bad Request** - Validación fallida
- **401 Unauthorized** - API Key inválida o faltante
- **404 Not Found** - Recurso no encontrado
- **500 Internal Server Error** - Error del servidor

### Ejemplo de Respuesta de Error

**Request (API Key inválida):**
```bash
curl -X POST http://localhost:8080/api/logs \
  -H "Content-Type: application/json" \
  -H "X-API-KEY: invalid-key" \
  -d '{"message": "Test", "logLevel": "INFO"}'
```

**Response (401 Unauthorized):**
```json
{
  "type": "https://api.loghub.com/errors/invalid-api-key",
  "title": "Invalid API Key",
  "status": 401,
  "detail": "El formato de la API Key es inválido",
  "timestamp": "2024-06-11T10:35:00Z"
}
```

## Seguridad

### API Key
- La validación de API Key es obligatoria solo para el endpoint `POST /api/logs`
- La API Key debe ser proporcionada en la cabecera HTTP `X-API-KEY`
- La API Key es un UUID único generado automáticamente al crear una aplicación

### Seguridad Configurada
- CSRF deshabilitado (para APIs REST)
- Sesiones sin estado (STATELESS)
- Swagger y endpoints públicos accesibles sin autenticación
- Filtro personalizado `ApiKeyFilter` para validación de API Keys

## Base de Datos

El proyecto utiliza **H2 Database** en memoria para desarrollo. Los esquemas se crean automáticamente al inicio.

### Tablas Principales
- **applications** - Registro de aplicaciones
- **logs** - Registro de logs

### Acceso a la Consola H2 (opcional)
```
http://localhost:8080/h2-console
```
- URL: `jdbc:h2:mem:loghubdb`
- Usuario: `sa`
- Contraseña: (vacía)

## Validaciones

### ApplicationCreateRequest
- `name`: Obligatorio, no vacío
- `description`: Obligatorio, no vacío
- `responsibleEmail`: Obligatorio, debe ser un email válido

### LogCreateRequest
- `message`: Obligatorio, no vacío
- `logLevel`: Obligatorio, debe ser uno de los valores del enum LogLevel

## Estructura de Respuestas

### ApplicationResponse
```json
{
  "id": "uuid",
  "name": "string",
  "description": "string",
  "responsibleEmail": "string",
  "apiKey": "uuid"
}
```

### LogResponse
```json
{
  "id": 0,
  "message": "string",
  "logLevel": "INFO|WARNING|ERROR|CRITICAL",
  "createdAt": "2024-06-11T10:30:00",
  "applicationId": "uuid"
}
```

## Desarrollo y Debugging

### Logs de Aplicación
El nivel de logging está configurado como:
- **root**: INFO
- **com.example.Ej12**: DEBUG
- **Spring Web**: INFO
- **Spring Security**: DEBUG

Puedes modificar estos niveles en `application.properties`

### Testing
Para ejecutar los tests:
```bash
mvn test
```

## Contribuciones
Este proyecto es parte de un ejercicio académico de desarrollo con Spring Boot.

## Licencia
Apache 2.0
