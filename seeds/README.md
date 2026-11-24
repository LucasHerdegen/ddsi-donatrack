# DonaTrack - Guía de Seeds de Datos

Este directorio contiene los scripts de inicialización de datos (**seeds**) para poblar el sistema y permitir probar de forma integral todos los flujos de usuario, roles, donaciones y mapas en el frontend y en la arquitectura de microservicios.

---

## 📂 Archivos del Seed

1. **[`seed-mysql.sql`](./seed-mysql.sql)**: Inicializa y puebla la base de datos relacional unificada `donatrack_db`:
   - Auth, Donaciones y Notificaciones: Usuarios (Auth), Donantes (`donante`), Entidades Beneficiarias, Categorías, Subcategorías, Necesidades, Donaciones Entrantes/Segmentadas, Bienes, Historial de Estados (Auditoría), Medios de Contacto y Notificaciones.
   - Incentivos y Gamificación: Categorías de donante (Colaborador, Sostenedor, Transformador), Misiones, Insignias, Donantes en Incentivos (`donante_incentivo`), Donaciones de Incentivos y Rankings mensuales (Top 3 destacados e historial en el primer día del mes).
2. **[`seed-mongo.js`](./seed-mongo.js)**: Inicializa y puebla la base documental de MongoDB (`ServicioLogisticaDB`):
   - `camiones`: 4 camiones con patentes, volúmenes, alturas y capacidades de carga.
   - `entregas`: Entregas con bienes, fotos, destino, entidad y estados correlacionados con MySQL.
   - `entregas_diarias`: Rutas planificadas con paradas y camiones asignados (mapeadas para telemetría).
   - `coordenadas`: Telemetría GPS en tiempo real para seguimiento interactivo de camiones en `/mis-donaciones` y panel de logística.

---

## 🚀 Instrucciones de Ejecución

> **Nota:** Si levantás los contenedores desde cero (o ejecutás `docker compose down -v` y luego `docker compose up -d`), los scripts ya están montados en `/docker-entrypoint-initdb.d/` dentro de `docker-compose.yml`, por lo que **se inicializan automáticamente**.
>
> Si los contenedores ya estaban corriendo con datos previos y querés reiniciar/recargar la data, ejecutá los comandos a continuación según tu sistema operativo:

### 1. Cargar Seed en MySQL

- **Recomendado (Multiplataforma y 100% seguro con UTF-8):**
  ```bash
  docker cp seeds/seed-mysql.sql donatrack-mysql:/tmp/seed-mysql.sql
  docker exec -i donatrack-mysql mysql -u root -prootpassword --default-character-set=utf8mb4 -e "source /tmp/seed-mysql.sql"
  ```

- **Linux / macOS / Git Bash (Directo):**
  ```bash
  docker exec -i donatrack-mysql mysql -u root -prootpassword --default-character-set=utf8mb4 < seeds/seed-mysql.sql
  ```

---

### 2. Cargar Seed en MongoDB

- **Cualquier Sistema Operativo (Docker CLI):**
  ```bash
  docker cp seeds/seed-mongo.js donatrack-mongogo:/tmp/seed-mongo.js
  docker exec -i donatrack-mongogo mongosh "mongodb://admin:SangucheDePaltaConTomateYQueso@localhost:27017/?authSource=admin" /tmp/seed-mongo.js
  ```

---

## 👥 Tabla de Usuarios y Credenciales (22 Usuarios)

Todas las contraseñas están pre-hasheadas con BCrypt compatible con Spring Security:
- **Administradores:** Contraseña `admin123`
- **Todos los demás usuarios:** Contraseña `password123`

| ID | Username | Rol | Email | Nombre / Razón Social | Nivel / Tipo | Caso de Prueba Principal |
|:---|:---|:---|:---|:---|:---|:---|
| **1** | `admin` | ADMIN | `admin@donatrack.org` | Administrador General | Gestión Depósito | Acceso al panel administrativo, asignaciones y rankings |
| **2** | `coordinador.deposito` | ADMIN | `deposito@donatrack.org` | Coordinador Depósito | Depósito | Recepción de donaciones y marcado de vencidas |
| **3** | `laura.gomez` | DONANTE | `laura.gomez@mail.com` | Laura Gómez | Transformador (Top 1) | **Seguimiento GPS en vivo** de donación en traslado en `/mis-donaciones`, donación entregada con fotos, y notificaciones |
| **4** | `martin.rodriguez` | DONANTE | `martin.rodriguez@mail.com` | Martín Rodríguez | Sostenedor (Pos 4) | **Seguimiento GPS en vivo** de donación en traslado en `/mis-donaciones`, donación entregada y notificaciones |
| **5** | `sofia.lopez` | DONANTE | `sofia.lopez@mail.com` | Sofía López | Transformador (Top 2) | **Seguimiento GPS en vivo**, donación entregada, donación `VENCIDA` y racha activa |
| **6** | `lucas.fernandez` | DONANTE | `lucas.fernandez@mail.com` | Lucas Fernández | Sostenedor (Top 3) | Donación con entrega fallida (`ENTREGA_FALLIDA`) y podio en ranking |
| **7** | `valentina.garcia` | DONANTE | `valentina.garcia@mail.com` | Valentina García | Colaborador | Donación entregada de útiles escolares para Landing |
| **8** | `diego.ramirez` | DONANTE | `diego.ramirez@mail.com` | Diego Ramírez | Colaborador | Donaciones de alimentos secos en depósito |
| **9** | `camila.torres` | DONANTE | `camila.torres@mail.com` | Camila Torres | Colaborador | Donante con historial previo |
| **10** | `facundo.diaz` | DONANTE | `facundo.diaz@mail.com` | Facundo Díaz | Colaborador | Donante particular |
| **11** | `florencia.ruiz` | DONANTE | `florencia.ruiz@mail.com` | Florencia Ruiz | Colaborador | Donante particular |
| **12** | `matias.benitez` | DONANTE | `matias.benitez@mail.com` | Matías Benítez | Sede Medrano UTN | Donante universitario |
| **13** | `techcorp.sa` | DONANTE | `donaciones@techcorp.com.ar` | TechCorp S.A. | Jurídico / Empresa | Donación entregada a Hospital Gandulfo y notificación corporativa |
| **14** | `supermercados.elahorro` | DONANTE | `rsolidaria@elahorro.com.ar` | Supermercados El Ahorro | Jurídico / Empresa | Donación `LISTA_PARA_ENTREGAR` y donación `ENTREGADA` |
| **15** | `arcos.plateados` | DONANTE | `contacto@arcosplateados.com` | Arcos Plateados S.A. | Jurídico / Empresa | Donación mobiliario en traslado en Camión 1 |
| **16** | `fundacion.solidaria` | DONANTE | `ayuda@fundacionsolidaria.org` | Fundación Solidaria | Jurídico / ONG | Donante institucional |
| **17** | `comedor.escobar` | ENTIDAD_BENEFICIARIA | `contacto@escobarsonrisas.org` | Comedor Escobar Sonrisas | Asistencia Alimentaria | Donación en camino y necesidad recurrente |
| **18** | `escuela.rural10` | ENTIDAD_BENEFICIARIA | `direccion@escuelarural10.edu.ar` | Escuela Rural N° 10 | Educación | Múltiples donaciones recibidas y necesidad urgente |
| **19** | `hospital.gandulfo` | ENTIDAD_BENEFICIARIA | `donaciones@hospitalgandulfo.gob.ar` | Hospital Gandulfo | Salud | Donación de abrigo invernal entregada |
| **20** | `hogar.sanmartin` | ENTIDAD_BENEFICIARIA | `hogarsanmartin@solidaridad.org` | Hogar de Niños San Martín | Niñez / Tutoría | Donación entregada de kits de higiene |
| **21** | `carlos.chofer` | CHOFER | `carlos.chofer@donatrack.org` | Carlos Chofer | Logística / Flota | Panel `/chofer/rutas`, inicio de traslado (Flujo 5) y reporte de entrega fallida (Flujo E3) |
| **22** | `maria.chofer` | CHOFER | `maria.chofer@donatrack.org` | María Chofer | Logística / Flota | Operación de recorridos de flota y reporte de incidencias |

---

## 📦 Matriz de Donaciones por Estado (Cobertura Completa)

| ID | Donante | Entidad Destino | Subcategoría | Estado Actual | Bienes Donados | Flujo a Probar |
|:---|:---|:---|:---|:---|:---|:---|
| **1** | Laura Gómez (ID 3) | *(Sin asignar)* | Frescos y Lácteos | `EN_DEPOSITO` | Sachets de leche y dulce de leche | Depósito / Asignación |
| **2** | Martín Rodríguez (ID 4) | *(Sin asignar)* | Sillas y Bancos | `EN_DEPOSITO` | 10 sillas ergonómicas de oficina | Depósito / Asignación |
| **3** | TechCorp S.A. (ID 13) | Hospital Gandulfo | Ropa de invierno | `ASIGNACION_REALIZADA` | 30 camperas térmicas | Asignación realizada, lista para ruta |
| **4** | El Ahorro (ID 14) | Comedor Escobar Sonrisas | No perecederos | `LISTA_PARA_ENTREGAR` | 80 paquetes de fideos spaghetti | Ruta planificada (Camión 2, EF 456 GH) |
| **5** | Arcos Plateados (ID 15) | Escuela Rural N° 10 | Mesas y Pupitres | `EN_TRASLADO` | 12 pupitres dobles de madera | En traslado (Camión 1, AB 123 CD) |
| **6** | El Ahorro (ID 14) | Comedor Escobar Sonrisas | No perecederos | `ENTREGADA` | 100 cajas de fideos guiseros (Con fotos) | **Landing Destacada #1 / Mapa interactivo** |
| **7** | Martín Rodríguez (ID 4) | Escuela Rural N° 10 | Sillas y Bancos | `ENTREGADA` | 20 sillas apilables (Con fotos) | **Landing Destacada #2 / Mis Donaciones** |
| **8** | TechCorp S.A. (ID 13) | Hospital Gandulfo | Ropa de invierno | `ENTREGADA` | 50 camperas térmicas (Con fotos) | **Landing Destacada #3 / Mis Donaciones** |
| **9** | Sofía López (ID 5) | *(Depósito)* | Frescos y Lácteos | `VENCIDA` | 30 yogures bebibles (Caducaron en depósito) | Justificación de vencimiento en depósito |
| **10** | Lucas Fernández (ID 6) | Hogar de Niños San Martín | Ropa de invierno | `ENTREGA_FALLIDA` | 25 frazadas polares | Justificación de entrega fallida ("Institución cerrada") |
| **11** | Laura Gómez (ID 3) | Comedor Escobar Sonrisas | Frescos y Lácteos | `EN_TRASLADO` | 20 quesos cremosos y manteca | **Seguimiento GPS en vivo en `/mis-donaciones`** (Camión 1, AB 123 CD) |
| **12** | Laura Gómez (ID 3) | Hogar de Niños San Martín | Kits de higiene | `ENTREGADA` | 40 kits familiares de higiene (Con fotos) | **Landing Destacada #4 / Mis Donaciones** |
| **13** | Martín Rodríguez (ID 4) | Escuela Rural N° 10 | Sillas y Bancos | `EN_TRASLADO` | 15 bancos de estudio individuales | **Seguimiento GPS en vivo en `/mis-donaciones`** (Camión 2, EF 456 GH) |
| **14** | Sofía López (ID 5) | Centro Comunitario Los Piletones | Legumbres y Granos | `ENTREGADA` | 60 bolsas de lentejas y garbanzos 1kg (Con fotos) | **Landing Destacada #5 / Mis Donaciones** |
| **15** | Valentina García (ID 7) | Escuela Rural N° 10 | Útiles escolares | `ENTREGADA` | 35 mochilas completas con útiles (Con fotos) | **Landing Page / Mapa de Entregadas** |
| **16** | Sofía López (ID 5) | Comedor Escobar Sonrisas | Ropa infantil | `EN_TRASLADO` | 25 camperas y buzos infantiles | **Seguimiento GPS en vivo en `/mis-donaciones`** (Camión 3, IJ 789 KL) |

---

## 🌟 Criterios de la Landing Page y Mapa de Entregadas

El frontend procesa las donaciones de la Landing (`/` y `/home`) y el mapa interactivo de entregadas (`/donaciones/mapa`) de acuerdo a las siguientes reglas del dominio:
1. **Consulta Unificada de Entregas Recientes:** Tanto la Landing (`/` y `/home`) como el mapa interactivo (`/donaciones/mapa`) solicitan `estado=ENTREGADA` (sin excluir el mes calendario en curso), garantizando que tanto los registros del seed (#6, #7, #8, #12, #14, #15) como cualquier entrega confirmada en el día aparezcan de inmediato.
2. **Top 5 Destacadas:** Ordena por fecha de entrega descendente (`fechaEntrega DESC`), mostrando las 5 entregas más recientes con el nombre de la institución beneficiaria y el detalle de bienes donados.
3. **Grilla de 3 Fotos:** Filtra las donaciones destacadas que poseen fotos de alta resolución en Unsplash para renderizar la galería visual de la landing.
4. **Agrupación y Marcadores en el Mapa:** Identifica las coordenadas no nulas de las entidades beneficiarias (5 ubicaciones reales en CABA y GBA: Escobar, Luján, Lomas de Zamora, San Martín y Villa Soldati), generando los marcadores interactivos en Leaflet con el detalle de las donaciones recibidas por cada entidad.

---

## 🗺️ Seguimiento GPS en Tiempo Real (`/mis-donaciones`)

Al ingresar con los donantes de prueba en `/mis-donaciones`, el mapa interactivo de Leaflet consulta `servicio-logistica` (`/api/telemetria/seguimiento/{id}`) y renderiza el camión en movimiento:
- **Laura Gómez (`laura.gomez` / `password123`):** Donación #11 (`EN_TRASLADO`), Camión 1 (`AB 123 CD`), en trayecto por Panamericana Km 35 hacia Escobar.
- **Martín Rodríguez (`martin.rodriguez` / `password123`):** Donación #13 (`EN_TRASLADO`), Camión 2 (`EF 456 GH`), en trayecto por Acceso Oeste Km 40 hacia Luján.
- **Sofía López (`sofia.lopez` / `password123`):** Donación #16 (`EN_TRASLADO`), Camión 3 (`IJ 789 KL`), en trayecto hacia Escobar.

---

## 🏆 Rankings Mensuales Consistentes (`/rankings`)

El servicio de incentivos almacena los rankings con la fecha del **primer día de cada mes** (`YYYY-MM-01`). El seed registra 3 períodos consistentes:
1. **Mes Actual:** Top 1: Laura Gómez (8 misiones), Top 2: Sofía López (6 misiones), Top 3: Lucas Fernández (5 misiones). Posiciones 4 a 8: Martín Rodríguez, TechCorp S.A., Diego Ramírez, Valentina García y El Ahorro.
2. **Mes Anterior (M-1):** Top 1: Sofía López (7 misiones), Top 2: Laura Gómez (6 misiones), Top 3: Supermercados El Ahorro (5 misiones).
3. **Histórico (M-2):** Top 1: Laura Gómez, Top 2: TechCorp S.A., Top 3: Sofía López.

El desplegable del frontend detecta automáticamente los meses disponibles con rankings registrados y permite navegar entre ellos con sus respectivas insignias Top 3.

---

## 🔔 Notificaciones para Donantes (`/notificaciones`)

Cada donante cuenta con medios de contacto predeterminados (Email y WhatsApp) y notificaciones registradas con timestamp reciente que notifican eventos clave del ciclo de vida:
- Misiones cumplidas e insignias desbloqueadas.
- Actualización de puestos y permanencia en el podio del Ranking Mensual.
- Salida del camión y seguimiento GPS en tiempo real para donaciones en traslado.
- Confirmación de entrega exitosa por parte de las entidades beneficiarias.
- Avisos de depósito y alertas operativas.
