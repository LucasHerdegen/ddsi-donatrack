

## Simulador de camiones (`script-camiones`)

Módulo en Java puro que simula la flota de camiones con rutas del día asignadas en `servicio-logistica`, siguiendo el trazado vial por calles (OSRM) y publicando coordenadas en RabbitMQ (`coordenadas.exchange` / `coordenadas.key` -> `coordenadas.queue`).

### Prerrequisitos
- `rabbitmq`, `mongodb` (con datos cargados, p. ej. `seeds/seed-mongo.js`) y `servicio-logistica` levantados.
- Acceso a OSRM (por defecto `https://router.project-osrm.org`, configurable).

### Ejecución con Maven

```powershell
mvn -pl script-camiones exec:java
```

Con parámetros personalizados (`-D` o variables de entorno equivalentes):

```powershell
mvn -pl script-camiones exec:java "-Dlogistica.url=http://localhost:8083" "-Dvelocidad.multiplicador=10" "-Dparada.espera.segundos=120"
```

| Propiedad (`-D`) | Variable de entorno | Default | Descripción |
|---|---|---|---|
| `logistica.url` | `LOGISTICA_URL` | `http://localhost:8083` | URL base de `servicio-logistica` |
| `osrm.url` | `OSRM_URL` | `https://router.project-osrm.org` | Motor OSRM para geometría vial |
| `rabbit.host` / `rabbit.port` | `RABBIT_HOST` / `RABBIT_PORT` | `localhost` / `5672` | Host y puerto de RabbitMQ |
| `rabbit.user` / `rabbit.pass` | `RABBIT_USER` / `RABBIT_PASS` | `guest` / `guest` | Credenciales de RabbitMQ |
| `intervalo.min.segundos` | `INTERVALO_MIN_SEGUNDOS` | `2.0` | Intervalo mínimo de publicación por camión |
| `intervalo.max.segundos` | `INTERVALO_MAX_SEGUNDOS` | `5.0` | Intervalo máximo de publicación por camión |
| `velocidad.kmh` | `VELOCIDAD_KMH` | `40.0` | Velocidad base simulada en km/h |
| `velocidad.multiplicador` | `VELOCIDAD_MULTIPLICADOR` | `10.0` | Factor de aceleración del tiempo simulado |
| `parada.espera.segundos` | `PARADA_ESPERA_SEGUNDOS` | `120.0` | Espera simulada en cada parada (en segundos) |
| `loop` | `LOOP` | `false` | Reinicia el recorrido desde el depósito al finalizar (`true` en Docker) |
| `osrm.fallback` | `OSRM_FALLBACK` | `false` | Usa trayecto interpolado si OSRM falla o da timeout (`true` en Docker) |

### Ejecución con Docker Compose (Perfil `simulador`)

Para iniciar el simulador continuo en contenedor junto al stack ya levantado:

```powershell
docker compose --profile simulador up -d --build script-camiones
```

Para detenerlo al finalizar la demo:

```powershell
docker compose --profile simulador stop script-camiones
```
