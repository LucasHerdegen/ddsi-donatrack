# DonaTrack

Plataforma para gestionar donaciones y seguirlas desde que entran al depósito hasta que llegan a la entidad beneficiaria. Conecta a donantes, entidades, choferes y administradores, y muestra en un mapa los camiones en camino.

Trabajo práctico anual de **Diseño de Sistemas de Información** (UTN FRBA, 2026), hecho en un equipo de 6 personas.

## Qué hace

- **Donaciones:** registro con fotos, seguimiento por estados y asignación a las necesidades de cada entidad.
- **Logística:** planificación de rutas, panel para choferes y ubicación de los camiones en vivo.
- **Incentivos:** misiones, insignias, categorías y ranking mensual de donantes.
- **Notificaciones:** avisos por email, SMS y WhatsApp.
- **Importación masiva:** alta y actualización de donantes desde un CSV de 20.000 filas.

## Arquitectura

```mermaid
flowchart LR
    B["Navegador"] --> F["Frontend<br/>Thymeleaf"]
    F -->|"REST / GraphQL"| G["API Gateway"]
    B -->|"gRPC-Web"| G
    G --- R[("Redis")]

    G --> A["Autenticación"]
    G --> D["Donaciones"]
    G --> L["Logística"]
    G --> I["Incentivos"]
    G --> N["Notificaciones"]

    A & D & I & N --- M[("MySQL")]
    L --- O[("MongoDB")]
    A & D & L & I & N <-->|"eventos"| Q{{"RabbitMQ"}}
    S["Simulador de camiones"] -->|"posición GPS"| Q
```

Los servicios se registran en Eureka. El gateway valida los JWT, limita la cantidad de solicitudes y corta las llamadas a un servicio caído para que el resto siga funcionando.

| Módulo | Puerto | Responsabilidad |
| :--- | :--- | :--- |
| `frontend` | 8085 | Interfaz web, renderizada en el servidor |
| `api-gateway` | 8086 | Punto de entrada: seguridad, límites y tolerancia a fallos |
| `service-registry` | 8761 | Descubrimiento de servicios con Eureka |
| `servicio-autenticacion` | 8080 | Registro, login, OAuth2 y emisión de JWT |
| `servicio-donaciones` | 8081 | Donantes, donaciones, entidades, necesidades y asignación |
| `servicio-incentivos` | 8082 | Misiones, insignias y rankings |
| `servicio-logistica` | 8083 | Camiones, rutas, entregas y seguimiento por gRPC |
| `servicio-notificaciones` | 8084 | Medios de contacto y envío de avisos |
| `script-camiones` | – | Simulador de recorridos GPS |

### Decisiones para mirar

Las 37 decisiones de arquitectura están documentadas en [`docs/ADRs.md`](docs/ADRs.md). Algunas:

- **ADR-002:** circuit breakers, timeouts y reintentos en el gateway.
- **ADR-010:** importación masiva por lotes, con consumidores de RabbitMQ concurrentes e idempotentes.
- **ADR-014:** patrón *Transactional Outbox* para no perder notificaciones si falla el proveedor.
- **ADR-032:** despliegue en una VM de Azure con Docker Compose y Caddy.

## Tecnologías

- **Backend:** Java 21, Spring Boot 3, Spring Cloud Gateway, gRPC, GraphQL
- **Datos y mensajería:** MySQL, MongoDB, Redis, RabbitMQ
- **Frontend:** Thymeleaf, Tailwind, Leaflet
- **Observabilidad:** OpenTelemetry, Prometheus, Loki, Tempo, Grafana
- **Calidad y despliegue:** JUnit 5, Mockito, Checkstyle, SpotBugs, Docker, GitHub Actions

## Cómo levantarlo

Necesitás Docker con Docker Compose. Son unos 19 contenedores, así que conviene tener varios GB de RAM libres.

```bash
git clone https://github.com/LucasHerdegen/ddsi-donatrack.git
cd ddsi-donatrack
docker compose up -d --build
```

La aplicación queda en <http://localhost:8085>, con datos de ejemplo ya cargados. Para ver camiones en movimiento, sumá el simulador:

```bash
docker compose --profile simulador up -d
```

| Usuario de prueba | Contraseña | Rol |
| :--- | :--- | :--- |
| `admin` | `admin123` | Administrador |
| `laura.gomez` | `password123` | Donante, con una entrega en camino |
| `comedor.escobar` | `password123` | Entidad beneficiaria |
| `carlos.chofer` | `password123` | Chofer |

El resto de los usuarios está en [`seeds/README.md`](seeds/README.md). Estas credenciales son solo para uso local.

Los envíos reales, las fotos en la nube y la publicación en redes necesitan claves propias en un archivo `.env`. Las variables están en [`deploy/cloud.env.example`](deploy/cloud.env.example).

**Otros paneles:** Grafana en <http://localhost:3000>, RabbitMQ en <http://localhost:15672> y Eureka en <http://localhost:8761>.

## Tests

El proyecto tiene más de 900 tests. Este comando los corre junto con Checkstyle y SpotBugs, igual que la CI:

```bash
mvn clean verify
```

Requiere Java 21 y Maven 3.9 o superior.
