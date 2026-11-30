# Guía de Despliegue Multi-Cloud 100% Gratuito — DonaTrack (Sin Tarjeta de Crédito)

Esta guía despliega el sistema completo de **DonaTrack** en la nube a costo **$0** y **sin tarjeta de crédito**, combinando una VM Linux de **Azure for Students** con servicios gestionados *Always Free* de múltiples proveedores.

---

## 1. Arquitectura Multi-Cloud Elegida

```
                    Internet (HTTPS 443 / HTTP/2 / gRPC-Web)
                                       │
                                  [DuckDNS / DNS]
                                       │
                 ┌─────────────────────▼─────────────────────┐
                 │  VM Linux Ubuntu 24.04 (Azure Students)   │
                 │  Firewall: SOLO puertos 22, 80 y 443      │
                 │                                           │
                 │  ┌──────────────┐                         │
                 │  │ Caddy (TLS)  │                         │
                 │  └──┬────────┬──┘                         │
                 │     │        │ /api/*, /graphql, gRPC-Web │
                 │  ┌──▼───┐ ┌──▼──────────┐                 │
                 │  │Front │ │ API Gateway │◄──► Redis Cloud │
                 │  │:8085 │ │   :8086     │     (Free 30MB) │
                 │  └──────┘ └──┬──────────┘                 │
                 │              │ Eureka (:8761) + H2C :9090 │
                 │  ┌───────────▼────────────────────────┐   │
                 │  │ 5 Microservicios Java 21 + OTel    │   │
                 │  │ + n8n (interno) + autoheal         │   │
                 │  └─┬────────┬────────┬────────┬───────┘   │
                 │    │        │        │        │           │
                 │    │        │        │  ┌─────▼────────┐  │
                 │    │        │        │  │otel-collector│  │
                 └────┼────────┼────────┼──┴──────┬───────┘  │
                      │        │        │         │          │
       ┌──────────────▼──┐  ┌──▼──────┐ │    ┌────▼────────┐ │
       │ TiDB Cloud      │  │MongoDB  │ │    │Grafana Cloud│ │
       │ Starter (MySQL) │  │Atlas M0 │ │    │Free (OTLP)  │ │
       └─────────────────┘  └─────────┘ │    └─────────────┘ │
                                        │                    │
                      ┌─────────────────▼───┐   ┌────────────▼─────┐
                      │ CloudAMQP LavinMQ   │   │ Supabase Storage │
                      │ Free (40 conns)     │   │ + CDN (ya activo)│
                      └─────────────────────┘   └──────────────────┘
```

### ¿Por qué Docker Compose + Caddy en 1 VM en lugar de Kubernetes?
- Un clúster gestionado (AKS) consume el crédito de USD 100 de Azure for Students en pocas semanas (solo el LoadBalancer público + 2 nodos `B2ms` superan USD 120/mes).
- Un k3s en 1 sola VM agrega ~500–800 MB de overhead sin aportar alta disponibilidad real (sigue siendo un único nodo).
- **Docker Compose + Caddy + `autoheal`** mantiene intactos Eureka, el doble puerto HTTP/gRPC-H2C de `servicio-logistica` (`8083`/`9090`), TLS automático y el aislamiento de red (ADR-004) usando ~3.4 GB de RAM en total.

---

## 2. Alta de Cuentas Gratuitas (Todas SIN tarjeta de crédito)

### Paso A — VM Linux en **Azure for Students** (USD 100 / 12 meses)
1. Ingresar a [azure.microsoft.com/free/students](https://azure.microsoft.com/free/students) con tu correo institucional `@frba.utn.edu.ar` (o a través del **GitHub Student Developer Pack**).
2. Crear una Virtual Machine:
   - **Imagen:** Ubuntu Server 24.04 LTS (x64 Gen2).
   - **Tamaño recomendado:** `Standard_B2ms` (2 vCPU, 8 GB RAM — holgado para compilar y correr todo) o `Standard_B2s` (2 vCPU, 4 GB RAM + 4 GB swap para estirar el crédito al máximo).
   - **Región:** `Brazil South` (menor latencia desde Argentina) o `East US` (más económica y cercana a TiDB/Atlas/Grafana US-East).
   - **Puertos de entrada (NSG):** habilitar `SSH (22)`, `HTTP (80)` y `HTTPS (443)`. No abrir ningún puerto `808x` ni `8761`.
3. *(Recomendado)* Activar **Auto-shutdown** en el panel de la VM (o detener/deallocar la VM cuando no se usa): una `B2ms` prendida ~4 h/día cuesta menos de USD 10/mes, por lo que los USD 100 alcanzan para todo el año.
4. Anotar la **IP pública** de la VM (conviene asignarla como estática en Azure para no actualizar el DNS al reiniciar).

### Paso B — Subdominio gratuito en **DuckDNS** (o dominio del GitHub Student Pack)
1. Entrar a [duckdns.org](https://www.duckdns.org/), crear un subdominio (ej. `donatrack-g04.duckdns.org`) y apuntarlo a la **IP pública** de tu VM de Azure.
2. Verificar propagación con `nslookup donatrack-g04.duckdns.org`.

### Paso C — MySQL 8 Managed: **TiDB Cloud Starter** (5 GiB gratis)
1. Crear cuenta en [tidbcloud.com](https://tidbcloud.com/) (sin tarjeta).
2. Crear un cluster **TiDB Cloud Starter** (región `us-east-1` recomendada).
3. En **Connect → Connect with Java (JDBC)**:
   - Generar contraseña y copiar `TIDB_HOST`, `TIDB_PORT` (`4000`), `MYSQL_USERNAME` y `MYSQL_PASSWORD`.
   - Armar `MYSQL_JDBC_URL` manteniendo los parámetros TLS y timezone ART de `deploy/cloud.env.example`:
     ```text
     jdbc:mysql://<TIDB_HOST>:4000/donatrack_db?sslMode=VERIFY_IDENTITY&enabledTLSProtocols=TLSv1.2,TLSv1.3&serverTimezone=America/Argentina/Buenos_Aires&createDatabaseIfNotExist=true
     ```

### Paso D — MongoDB Managed: **MongoDB Atlas M0 Free** (512 MB gratis)
1. Crear cuenta en [mongodb.com/atlas](https://www.mongodb.com/atlas) y un cluster **M0 Free**.
2. En **Database Access**: crear un usuario con rol *Read and write to any database*.
3. En **Network Access**: agregar la **IP pública de tu VM de Azure** (o `0.0.0.0/0` solo si tu IP cambia).
4. En **Connect → Drivers**: copiar la cadena `mongodb+srv://...` en `MONGODB_URI`.

### Paso E — Redis Managed: **Redis Cloud Free** (30 MB gratis)
1. Crear cuenta en [redis.io/cloud](https://redis.io/cloud/) (plan **Free Essentials 30 MB**, sin tarjeta).
2. Copiar el `Public endpoint` (`host:port`) y la `Default user password`.
3. Armar `REDIS_URL=redis://default:<PASSWORD>@<HOST>:<PORT>` (o `rediss://...` si usás Upstash o habilitás TLS).

### Paso F — Broker AMQP Managed: **CloudAMQP Free** (40 conexiones gratis)
1. Crear cuenta en [cloudamqp.com](https://www.cloudamqp.com/) (sin tarjeta).
2. Crear una instancia **Loyal Lemming (LavinMQ — Free)**: ofrece 2M mensajes/mes, 40 conexiones simultáneas y 200 colas (totalmente compatible con AMQP 0-9-1 y Spring AMQP).
3. Copiar la **AMQPS URL** (`amqps://user:pass@host/vhost`) en `AMQP_URI`.

### Paso G — Observabilidad Managed: **Grafana Cloud Free** (OTLP nativo)
1. Crear cuenta en [grafana.com](https://grafana.com/) (Free Forever, sin tarjeta).
2. Ir a **Connections → Add new connection → OpenTelemetry (OTLP) → Configure**.
3. Generar un **API Token** y copiar:
   - `GRAFANA_CLOUD_OTLP_ENDPOINT` (ej. `https://otlp-gateway-prod-us-east-0.grafana.net/otlp`)
   - `GRAFANA_CLOUD_INSTANCE_ID` (número de instancia)
   - `GRAFANA_CLOUD_API_KEY`
4. *(Opcional)* Importar el dashboard prearmado del repositorio `observabilidad/grafana/dashboards/donatrack-servicios.json` desde **Dashboards → New → Import** en tu Grafana Cloud.

### Paso H — Object Storage y CDN: **Supabase Storage**
Ya lo tienen desplegado. Reutilizar `SUPABASE_URL`, `SUPABASE_SECRET_KEY` y `SUPABASE_BUCKET=assets` del bucket público.

---

## 3. Despliegue en la VM Paso a Paso

1. **Conectarse por SSH y preparar la VM:**
   ```bash
   ssh azureuser@<IP_PUBLICA_VM>
   git clone <URL_DE_TU_REPO> donatrack
   cd donatrack
   sudo bash deploy/scripts/setup-vm-ubuntu.sh
   # Cerrar y volver a entrar por SSH para aplicar el grupo docker
   exit
   ```

2. **Configurar variables de entorno (`.env.cloud`):**
   ```bash
   cd ~/donatrack
   cp deploy/cloud.env.example .env.cloud
   chmod 600 .env.cloud
   # Generar JWT_SECRET criptograficamente seguro:
   openssl rand -base64 64 | tr -d '\n'; echo
   nano .env.cloud
   ```
   Completar todas las credenciales de los pasos A–H y los tokens de integraciones externas (OAuth2, SendGrid, Twilio, Browserless, Mastodon, Route Generator).

3. **Cargar seeds iniciales en TiDB Cloud y MongoDB Atlas:**
   ```bash
   bash deploy/scripts/seed-cloud.sh .env.cloud
   ```

4. **Construir y levantar el stack completo:**
   ```bash
   docker compose -f docker-compose.cloud.yml --env-file .env.cloud config -q
   docker compose -f docker-compose.cloud.yml --env-file .env.cloud up -d --build
   ```
   > La primera compilación Maven dentro de Docker tarda unos minutos (usa cache BuildKit en `/root/.m2` para las siguientes).

5. **Verificar que todos los contenedores estén `Up (healthy)`:**
   ```bash
   docker compose -f docker-compose.cloud.yml --env-file .env.cloud ps
   ```

6. **(Opcional) Encender el simulador de camiones en vivo:**
   ```bash
   docker compose -f docker-compose.cloud.yml --env-file .env.cloud --profile simulador up -d --build script-camiones
   ```

---

## 4. Callbacks Externos y Administración Segura

1. **Google OAuth2 (Google Cloud Console):**
   - Agregar `https://<TU_DOMINIO>/login/oauth2/callback/google` en *Authorized redirect URIs*.
2. **GitHub OAuth2 (GitHub Developer Settings):**
   - Configurar *Authorization callback URL* en `https://<TU_DOMINIO>/login/oauth2/callback/github`.
3. **Optimizador de rutas externo (Route Generator de la cátedra):**
   - Registrar el callback HTTPS público: `https://<TU_DOMINIO>/api/webhook/rutas`.
4. **Inspeccionar la UI de n8n sin exponerla a Internet:**
   `n8n` escucha únicamente en `127.0.0.1:5678` de la VM. Abrí un túnel SSH desde tu PC cuando necesites ver ejecuciones:
   ```bash
   ssh -L 5678:127.0.0.1:5678 azureuser@<IP_PUBLICA_VM>
   ```
   Luego ingresá a `http://localhost:5678`.

---

## 5. Verificación Rápida Post-Despliegue

1. **HTTPS y Landing:** abrir `https://<TU_DOMINIO>` y comprobar certificado Let's Encrypt válido + imágenes desde Supabase CDN.
2. **Login + Rate Limit en Redis Cloud:** ingresar como `admin` / `admin123` (o `laura.gomez` / `password123`) y verificar headers `X-Rate-Limit-Remaining` en `https://<TU_DOMINIO>/api/categorias`.
3. **Telemetría gRPC-Web en vivo:** iniciar sesión como `laura.gomez`, entrar a `/mis-donaciones` y verificar en DevTools Network que `POST https://<TU_DOMINIO>/com.donatrack.logistica.grpc.CamionTrackingService/SeguirCamiones` responde `200` con streaming activo.
4. **Observabilidad:** abrir **Grafana Cloud → Explore** y verificar métricas, trazas y logs de los 8 servicios con `deployment.environment="prod"`.

---

## 6. Fixes, Redeploy y Operación desde Cualquier Computadora (CI/CD)

### Opción A — Auto-deploy en cada `git push` + control manual desde GitHub Actions
El workflow `.github/workflows/deploy-cloud.yml` funciona de **dos maneras** desde cualquier computadora:

1. **Auto-deploy inteligente en cada `git push` a `entrega_6` (o `main`):**
   - Detecta automáticamente qué módulos cambiaron (`frontend`, `api-gateway`, `servicio-*`) y reconstruye **solo esos contenedores** (~35–45 s), preservando `.env.cloud`.
   - Si modificás `pom.xml`, `Dockerfile`, `docker-compose.cloud.yml` o `deploy/Caddyfile`, despliega el stack completo.
   - Si la VM de Azure está apagada (por ej. después del auto-shutdown de las 02:00 AM), emite un aviso y finaliza sin poner cruz roja al commit.
2. **Control manual (`Run workflow`) desde GitHub → Actions → `Deploy Multi-Cloud (Azure VM)`:**
   - Permite elegir `action` (`deploy`, `stop`, `start`, `restart`, `status`, `logs`) y `service` (`all` o cualquier servicio, incluido `script-camiones` para la demo y `servicio-notificaciones` para el Flujo de Resiliencia).

**Secretos requeridos una sola vez** en GitHub → **Settings → Secrets and variables → Actions → New repository secret**:
- `AZURE_VM_HOST`: IP pública estática de la VM (`20.80.21.245`)
- `AZURE_VM_USER`: `azureuser`
- `AZURE_VM_SSH_KEY`: contenido completo de tu clave privada SSH (`donatrack_azure_ed25519`)

### Opción B — Directo en la VM (por SSH o desde Azure Portal → *Ejecutar comando*)
Si querés correr `git pull` directo desde la VM en un repositorio privado de GitHub, agregá la clave pública de despliegue de la VM (`~/.ssh/github_deploy_ed25519.pub`) en GitHub → **Settings → Deploy keys** (solo lectura). Luego podés ejecutar:

```bash
# Actualizar y reconstruir un solo microservicio (~30–45 s):
bash ~/donatrack/deploy/scripts/redeploy.sh frontend

# Actualizar y reconstruir todo el stack:
bash ~/donatrack/deploy/scripts/redeploy.sh

# Encender el simulador de camiones GPS en vivo:
bash ~/donatrack/deploy/scripts/redeploy.sh script-camiones
```

> **Tip para la defensa desde otra PC:** Si la VM se apagó automáticamente a las 02:00 AM ART, podés prenderla desde cualquier navegador entrando a [portal.azure.com](https://portal.azure.com/) → **Máquinas virtuales → `donatrack-vm` → Iniciar**. Todos los contenedores se levantan solos en ~90 s.

