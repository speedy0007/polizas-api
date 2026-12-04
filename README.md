# API de Gestión de Pólizas

API REST en **Spring Boot 3.3 / Java 17** para gestionar pólizas de arrendamiento **individuales** y **colectivas**, sus riesgos y la notificación al CORE de seguros a través de un servicio agnóstico de edición (simulado con `/core-mock/evento`).

## Requisitos

- Java 17 o superior (verificar con `java -version`)
- Maven **no** es necesario: el proyecto trae un wrapper (`mvnw` / `mvnw.cmd`) que lo descarga la primera vez.

## Cómo ejecutar

```bash
# Windows (CMD o PowerShell, desde la carpeta del proyecto)
mvnw.cmd spring-boot:run

# Linux / Mac
./mvnw spring-boot:run

# Empaquetar y correr el jar
mvnw.cmd clean package
java -jar target/polizas-api-1.0.0.jar
```

La API queda en `http://localhost:8080`. Usa H2 en memoria y carga datos de ejemplo (`src/main/resources/data.sql`) al iniciar.

Variables de entorno opcionales:

| Variable        | Default                  | Uso                                           |
|-----------------|--------------------------|-----------------------------------------------|
| `API_KEY`       | `123456`                 | Valor esperado en el header `x-api-key`       |
| `IPC`           | `0.0520`                 | IPC (fracción) usado al renovar si no se envía |
| `CORE_BASE_URL` | `http://localhost:8080`  | URL de la capa media (servicio de edición)    |

## Pruebas

```bash
mvnw.cmd test      # Linux/Mac: ./mvnw test
```

- `PolizaTest`: pruebas unitarias de las reglas de negocio en el dominio.
- `PolizaApiIntegrationTest`: pruebas de punta a punta con MockMvc (seguridad, endpoints, códigos HTTP y notificación al CORE).

## Seguridad

Todas las peticiones requieren el header:

```
x-api-key: 123456
```

Sin él, o con un valor distinto, la respuesta es `401`. Se exceptúan `/actuator/health` y `/h2-console` (solo desarrollo).

## Endpoints

| Método | Ruta                          | Descripción                                                          |
|--------|-------------------------------|----------------------------------------------------------------------|
| GET    | `/polizas?tipo=&estado=`      | Lista pólizas. Filtros opcionales: `tipo` (INDIVIDUAL, COLECTIVA), `estado` (ACTIVA, RENOVADA, CANCELADA) |
| GET    | `/polizas/{id}`               | Detalle de una póliza (apoyo al front)                               |
| GET    | `/polizas/{id}/riesgos`       | Riesgos de la póliza                                                 |
| POST   | `/polizas/{id}/renovar`       | Renueva: canon y prima + IPC, estado `RENOVADA`. Body opcional `{"ipc":0.052}` |
| POST   | `/polizas/{id}/cancelar`      | Cancela la póliza y todos sus riesgos                                |
| POST   | `/polizas/{id}/riesgos`       | Agrega un riesgo (solo pólizas `COLECTIVA`)                          |
| POST   | `/riesgos/{id}/cancelar`      | Cancela un riesgo                                                    |
| POST   | `/core-mock/evento`           | Mock del CORE: solo registra en logs el evento recibido             |

### Ejemplos con curl

```bash
H='x-api-key: 123456'

# Listar colectivas activas
curl -s -H "$H" "http://localhost:8080/polizas?tipo=COLECTIVA&estado=ACTIVA"

# Riesgos de la póliza 2
curl -s -H "$H" http://localhost:8080/polizas/2/riesgos

# Renovar con el IPC configurado
curl -s -X POST -H "$H" http://localhost:8080/polizas/1/renovar

# Renovar con un IPC específico (10 %)
curl -s -X POST -H "$H" -H 'Content-Type: application/json' -d '{"ipc":0.10}' http://localhost:8080/polizas/4/renovar

# Agregar riesgo a una colectiva
curl -s -X POST -H "$H" -H 'Content-Type: application/json' \
  -d '{"direccionInmueble":"Calle 80 # 10-20","arrendatario":"Ana Ruiz","arrendador":"Luis Mora"}' \
  http://localhost:8080/polizas/2/riesgos

# Cancelar un riesgo
curl -s -X POST -H "$H" http://localhost:8080/riesgos/3/cancelar

# Cancelar una póliza (cancela sus riesgos)
curl -s -X POST -H "$H" http://localhost:8080/polizas/2/cancelar

# Mock del CORE
curl -s -X POST -H "$H" -H 'Content-Type: application/json' \
  -d '{"evento":"ACTUALIZACION","polizaId":555}' http://localhost:8080/core-mock/evento
```

### Datos de ejemplo

| id | número   | tipo       | estado    | riesgos |
|----|----------|------------|-----------|---------|
| 1  | IND-0001 | INDIVIDUAL | ACTIVA    | 1       |
| 2  | COL-0001 | COLECTIVA  | ACTIVA    | 2       |
| 3  | COL-0002 | COLECTIVA  | CANCELADA | 1 (cancelado) |
| 4  | IND-0002 | INDIVIDUAL | ACTIVA    | 1       |

## Reglas de negocio implementadas

| Regla                                              | Dónde                          | Respuesta |
|----------------------------------------------------|--------------------------------|-----------|
| Prima = canon mensual × meses de vigencia          | `Poliza.calcularPrima`         | —         |
| Renovar: canon × (1 + IPC), recalcula prima, nueva vigencia por el mismo periodo, estado `RENOVADA` | `Poliza.renovar` | 200 |
| No se puede renovar una póliza cancelada           | `Poliza.renovar`               | 422       |
| Cancelar póliza cancela todos sus riesgos          | `Poliza.cancelar`              | 200       |
| Solo `COLECTIVA` admite agregar riesgos; una `INDIVIDUAL` tiene un único riesgo | `Poliza.agregarRiesgo` | 422 |
| No se agregan riesgos a pólizas canceladas         | `Poliza.agregarRiesgo`         | 422       |
| No se cancela dos veces una póliza o un riesgo     | `Poliza.cancelar`, `Riesgo.cancelar` | 422 |
| Toda acción que modifica estado notifica al CORE   | `CoreSyncListener`             | —         |

Códigos de error: `400` datos inválidos, `401` sin api key, `404` no existe, `409` conflicto de concurrencia, `422` regla de negocio violada. Todas las respuestas de error tienen el mismo formato JSON (`timestamp`, `status`, `error`, `mensaje`, `path`, `detalles`).

## Estructura y decisiones de diseño

```
src/main/java/com/seguros/polizas
├── controller/     PolizaController, RiesgoController, CoreMockController
├── service/        PolizaService (orquesta: busca, aplica regla, publica evento)
├── repository/     PolizaRepository, RiesgoRepository (Spring Data JPA)
├── domain/         Poliza (agregado raíz), Riesgo, enums de tipo y estado
├── dto/            Records de request/response (no se exponen entidades)
├── integration/    CoreEdicionPort (puerto), CoreEdicionRestAdapter, CoreSyncListener
├── config/         ApiKeyFilter, TraceIdFilter, AppProperties
└── exception/      Excepciones de negocio + GlobalExceptionHandler
```

- **Modelo de dominio rico:** las reglas viven en `Poliza` y `Riesgo`, no en el servicio. Así se prueban sin Spring y no se duplican.
- **Puerto y adapter hacia el CORE (hexagonal):** el servicio no conoce HTTP; cambiar el mock por la URL real de WebLogic es solo configuración (`CORE_BASE_URL`).
- **Notificación después del commit:** `@TransactionalEventListener(AFTER_COMMIT)` garantiza que el CORE no reciba cambios que fallaron localmente.
- **Resiliencia básica:** timeout de 3 s y 2 intentos. Si el CORE no responde queda un log `PENDIENTE_REPROCESO_CORE` con la póliza y la operación.
- **Concurrencia:** `@Version` (bloqueo optimista) en `Poliza`; una modificación simultánea responde `409`.
- **Observabilidad:** cada petición lleva un `x-trace-id` (generado o recibido) que aparece en todos los logs, incluida la llamada al CORE.

## Qué haría para producción

- Base de datos real (PostgreSQL u Oracle) con migraciones Flyway en lugar de `ddl-auto`.
- Patrón **Outbox** + mensajería (Kafka/RabbitMQ) para la sincronización con el CORE y las notificaciones por correo/SMS, con reintentos y DLQ.
- Circuit breaker con Resilience4j en el adapter del CORE.
- OAuth2/JWT en el API Gateway en lugar de api key fija; secretos en un vault.
- Paginación en `GET /polizas`, OpenAPI/Swagger, métricas con Micrometer/Prometheus y trazas con OpenTelemetry.
- Endpoint de creación de pólizas y renovación automática programada (job que renueva las pólizas próximas a vencer).
