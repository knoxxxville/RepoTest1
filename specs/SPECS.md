# Especificaciones del proyecto — ai-dev-system

## 1. Información general

| Campo | Valor |
|-------|--------|
| **Nombre** | ai-dev-system |
| **Grupo** | com.ai |
| **Artefacto** | ai-dev-system |
| **Versión** | 1.0.0-SNAPSHOT |
| **Descripción** | Sistema de desarrollo IA — Spring Boot 3.x |

---

## 2. Stack técnico

| Tecnología | Versión / Uso |
|------------|----------------|
| **Java** | 21 |
| **Spring Boot** | 3.4.1 |
| **Build** | Maven |
| **Base de datos** | MySQL (driver `mysql-connector-j`) |

### Dependencias principales

- **Spring Web** — API REST
- **Spring Data JPA** — Persistencia y repositorios
- **MySQL Driver** — Conexión a MySQL (scope `runtime`)
- **Lombok** — Reducción de boilerplate (opcional)
- **Springdoc OpenAPI** — Documentación OpenAPI 3 + Swagger UI (v2.8.3)
- **Spring Boot Test** — Pruebas (scope `test`)

---

## 3. Estructura del proyecto

```
ai-dev-system/
├── pom.xml
├── specs/
│   └── SPECS.md          # Este documento
├── src/
│   ├── main/
│   │   ├── java/com/ai/
│   │   │   ├── AiDevSystemApplication.java
│   │   │   └── controller/
│   │   │       └── HealthController.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/ai/
│           └── AiDevSystemApplicationTests.java
└── .gitignore
```

- **Paquete base:** `com.ai`
- **Clase principal:** `com.ai.AiDevSystemApplication`

---

## 4. Configuración

### 4.1 Servidor

- **Puerto:** 8080

### 4.2 Base de datos (MySQL)

- **URL:** `jdbc:mysql://localhost:3306/ai_dev_system`
- **Usuario:** `root` (configurable)
- **Driver:** `com.mysql.cj.jdbc.Driver`

### 4.3 JPA / Hibernate

- **ddl-auto:** `update`
- **show-sql:** `true`
- **format_sql:** `true`

### 4.4 Documentación API (Springdoc)

- **OpenAPI JSON:** `/api-docs`
- **Swagger UI:** `/swagger-ui.html`

---

## 5. API REST (actual)

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/health` | Estado de la aplicación (`status`, `application`) |

---

## 6. Comandos Maven útiles

```bash
mvn clean compile          # Compilar
mvn spring-boot:run        # Ejecutar aplicación
mvn test                   # Ejecutar tests
mvn package                # Generar JAR
```

---

## 7. URLs de interés (desarrollo)

- Aplicación: http://localhost:8080
- Health: http://localhost:8080/health
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

---

## 8. Convenciones

- Código y comentarios en español cuando sea conveniente para el equipo.
- Entidades y DTOs en paquetes `com.ai.entity`, `com.ai.dto`, etc.
- Controladores REST en `com.ai.controller`.
- Servicios en `com.ai.service`, repositorios en `com.ai.repository`.
- Lombok disponible para modelos y DTOs (`@Getter`, `@Setter`, `@Builder`, `@Slf4j`, etc.).

---

*Documento generado para el proyecto ai-dev-system. Actualizar al añadir módulos o cambiar stack.*
