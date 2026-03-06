# Análisis de arquitectura — ai-dev-system

## 1. Arquitectura actual

### 1.1 Estructura de paquetes

```
com.ai
├── domain/          # Enums (Channel, CardStatus)
├── entity/          # JPA (Customer, DebitCard)
├── dto/             # Request/Response
├── repository/      # Spring Data JPA
├── service/         # Lógica de negocio
├── controller/      # REST API
└── exception/       # Excepciones + GlobalExceptionHandler
```

### 1.2 Patrón actual

- **Arquitectura en capas** (Controller → Service → Repository)
- **Monolito** con una sola base de datos
- **Acoplamiento:** Service depende directamente de repositorios JPA y entidades
- **Dominio:** Entidades JPA mezclan persistencia y modelo de dominio

### 1.3 Fortalezas

- Separación básica Controller / Service / Repository
- DTOs separados de entidades
- GlobalExceptionHandler centralizado
- Tests unitarios en el servicio con Mockito
- OpenAPI documentado

---

## 2. Mejoras para escalabilidad

### 2.1 Base de datos

| Problema | Mejora |
|----------|--------|
| Una sola BD para todo | **Separar esquemas** por bounded context (customers, cards) para futura partición |
| Sin índices explícitos | Añadir índices en `customer_id`, `request_id`, `status` en `debit_cards` |
| `ddl-auto=update` en prod | Usar **Flyway/Liquibase** y `ddl-auto=validate` en producción |

### 2.2 Caché

- **Spring Cache** para lecturas frecuentes (ej. validación de cliente)
- **Caffeine** o Redis para datos que se consultan mucho
- Cachear `Customer` por ID si el volumen de consultas lo justifica

### 2.3 Procesamiento asíncrono

- Para operaciones pesadas o secundarias: `@Async` o colas (RabbitMQ/Kafka)
- Mantener el endpoint síncrono para la respuesta inmediata; delegar notificaciones/auditoría en background

### 2.4 Configuración externa

- Externalizar configuración (Spring Cloud Config, variables de entorno)
- Perfiles: `dev`, `test`, `prod` con distintos datasources y niveles de log

### 2.5 Conexiones y pool

- Configurar **HikariCP** (pool size, timeout) según carga esperada
- Monitorear métricas de conexiones y queries lentas

---

## 3. Mejoras para testabilidad

### 3.1 Interfaces para servicios

| Actual | Mejora |
|--------|--------|
| `DebitCardService` concreta | Definir `DebitCardService` como **interface** y `DebitCardServiceImpl` como implementación |
| Controller inyecta clase concreta | Controller inyecta la interface → más fácil mockear en tests |

### 3.2 Ports & Adapters (Hexagonal)

- **Puerto:** `DebitCardIssuePort` (interface)
- **Adaptador:** `DebitCardService` implementa el puerto
- **Adaptador de persistencia:** `CustomerRepository` detrás de `CustomerPort` (interface)
- Permite tests sin Spring ni base de datos, solo con mocks de puertos

### 3.3 Tests de integración

- Tests de **controller** con `@WebMvcTest` + `@MockBean` del service
- Tests de **repositorio** con `@DataJpaTest` y H2
- Tests **end-to-end** con `@SpringBootTest` y Testcontainers (opcional)

### 3.4 Dependencias inyectables

- Evitar `Channel.from()` estático: inyectar un `ChannelValidator` o `ChannelResolver`
- Evitar `UUID.randomUUID()` directo: inyectar `IdGenerator` para poder mockear en tests

### 3.5 Cobertura

- Extender JaCoCo a más paquetes (controller, exception handler)
- Tests para `GlobalExceptionHandler` (verificar códigos HTTP y formato de error)

---

## 4. Mejoras para preparación a microservicios

### 4.1 Bounded contexts

Identificar dominios que puedan ser servicios independientes:

| Contexto | Responsabilidad | Servicio potencial |
|----------|-----------------|--------------------|
| **Customer** | Gestión de clientes | `customer-service` |
| **Debit Card** | Emisión y estado de tarjetas | `debit-card-service` |

### 4.2 Desacoplar Customer

| Actual | Mejora |
|-------|--------|
| `DebitCardService` usa `CustomerRepository` directamente | **Customer como servicio externo:** `CustomerClient` (Feign/RestTemplate) que llama a `customer-service` |
| Entidad `Customer` en el mismo módulo | Eliminar entidad local; el servicio de tarjetas solo conoce `customerId` y datos mínimos necesarios |

### 4.3 API contracts

- Definir **contratos OpenAPI** compartidos (módulo o repo separado)
- Versionado de API: `/api/v1/debit-cards/issue`
- Mantener compatibilidad hacia atrás en cambios de contrato

### 4.4 Comunicación entre servicios

- **Síncrona:** REST con OpenFeign o WebClient
- **Asíncrona:** eventos (Kafka/RabbitMQ) para operaciones que no requieren respuesta inmediata
- **Resiliencia:** Circuit Breaker (Resilience4j), retries, timeouts

### 4.5 Base de datos por servicio

- Cada microservicio con **su propia BD**
- `debit-card-service`: solo tablas de tarjetas
- `customer-service`: solo tablas de clientes
- Evitar joins entre bases de distintos servicios

### 4.6 Configuración y descubrimiento

- **Spring Cloud Config** para configuración centralizada
- **Eureka/Consul** para service discovery (opcional al inicio)
- **API Gateway** (Spring Cloud Gateway) para enrutar y centralizar autenticación

### 4.7 Observabilidad

- **Actuator** con health, metrics, info
- **Trazas distribuidas** (Micrometer Tracing, OpenTelemetry)
- **Logs estructurados** (JSON) para agregación en ELK/Loki

### 4.8 Estructura de módulos Maven (preparación)

```
ai-dev-system/
├── ai-dev-system-parent/          # POM padre
├── ai-dev-system-api/             # DTOs, contratos OpenAPI compartidos
├── ai-dev-system-debit-card/      # Módulo tarjetas (actual)
└── ai-dev-system-customer/       # Futuro: módulo clientes
```

---

## 5. Roadmap sugerido

### Fase 1 — Corto plazo (1–2 sprints)

1. Introducir interfaces para servicios
2. Añadir Flyway/Liquibase
3. Tests de controller con `@WebMvcTest`
4. Versionado de API (`/api/v1/`)
5. Actuator con health y métricas

### Fase 2 — Medio plazo (2–4 sprints)

1. Módulo `api` con DTOs y contratos compartidos
2. Separar bounded contexts en paquetes
3. Inyectar `IdGenerator` y `ChannelValidator`
4. Caché para consultas de clientes (si aplica)
5. Perfiles y configuración externa

### Fase 3 — Largo plazo (microservicios)

1. Extraer `customer-service` como servicio independiente
2. `DebitCardService` consume Customer vía HTTP/gRPC
3. Eventos para operaciones asíncronas
4. API Gateway y service discovery
5. Observabilidad (trazas, métricas, logs)

---

*Documento de análisis — ai-dev-system. Revisar según evolución del proyecto.*
