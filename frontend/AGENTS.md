# AGENTS.md — Módulo `frontend` (Cliente Liviano SSR — Puerto 8085)

Reglas específicas aplicables al módulo `frontend`. Complementa el `AGENTS.md` raíz.

## 1. Arquitectura y Flujo de Datos
- **Cliente liviano desacoplado:** El frontend **no** tiene base de datos ni reglas de negocio críticas. Toda lectura/escritura pasa por `RestClient` (`config/RestClientConfig.java`) hacia `${api.base-url}` (`api-gateway:8086`).
- **Patrón de capas:** `Controller` → `Service` (interfaz) → `ServiceImplem` (`RestClient`) → `dto/api/*` (contrato backend) → `dto/vistas/*` (modelo para Thymeleaf).
- **Propagación de sesión e IP:** `RestClientConfig` inyecta automáticamente:
  - `Authorization: Bearer <token>` tomado de `HttpSession` (`AuthController.ATRIBUTO_SESION` → `SesionUsuario`).
  - `X-Forwarded-For` con la IP del cliente para que el Rate Limiter de `api-gateway` identifique al usuario real y no al contenedor del frontend.
  - Manejo de HTTP `429 Too Many Requests` lanzando `DemasiadasSolicitudesException` (capturada por `handlers/RateLimitExceptionHandler.java` → `templates/error/429.html`).
- **Timeouts:** `RestClient` tiene `connectTimeout=2s` y `readTimeout=5s`. Manejar errores de conexión/timeout en servicios con degradación elegante (sin pantallas 500 crudas).

## 2. Seguridad, Roles y Rutas
- `SecurityConfig.java` delega el code exchange OAuth2 (Google/GitHub) a Spring Security y deja el control de vistas a sesión + interceptores.
- **No** quitar ni relajar los interceptores registrados en `WebMvcConfig.java`:
  - `RegistroPendienteInterceptor`: obliga a completar el perfil tras registro/SSO.
  - `AdminAuthInterceptor`: protege rutas administrativas (`/admin/**`, `/camiones/**`, `/asignaciones/**`, `/donantes/**`, `/rankings/**`, etc.) redirigiendo a `/forbidden` (403) si `!SeguridadUtil.esAdmin(...)`.
  - `ChoferAuthInterceptor`: protege `/chofer/**` (permite `CHOFER` y `ADMIN`; sin sesión redirige a `/login`, otro rol a `/forbidden`).
  - `EntidadAuthInterceptor`: protege `/entidad/**` (permite exclusivamente `ENTIDAD_BENEFICIARIA`; sin sesión redirige a `/login`, otro rol —incluido `ADMIN`— a `/forbidden`).
- Si se agrega una nueva ruta exclusiva de `ADMIN`, registrarla obligatoriamente en `WebMvcConfig.addInterceptors(...)` y validar también en el backend (defensa en profundidad).

## 3. Plantillas Thymeleaf, Tailwind y JS
- **Layout base:** Todas las páginas estándar usan `templates/layout/base.html` (fragmento `contenido`) y páginas de auth usan `templates/layout/auth.html`.
- **Estilos:** Tailwind CSS (tokens definidos en `base.html`: `primary: '#4f46e5'`, `primary-hover: '#4338ca'`, `accent: '#f43f5e'`, fuente `Inter`) + `/css/styles.css`.
- **Modales:** Los modales (`data-abre-modal`) deben renderizarse al final del `<body>`, nunca dentro del `<header sticky z-50>` para evitar bugs de `z-index`/stacking context.
- **Verbos HTTP en formularios:** `spring.mvc.hiddenmethod.filter.enabled=true` está activo para `PUT`/`DELETE` vía `_method`.
- **Validación de formularios:** Usar Jakarta Validation (`@NotBlank`, `@Min`, `@Future`, etc.) en `forms/*` junto con `BindingResult` para mostrar mensajes claros campo por campo (Flujo de Error 2).
- **SpotBugs y `forms/*`:** `spotbugs-exclude.xml` excluye `EI_EXPOSE_REP`/`EI_EXPOSE_REP2` en `com.donatrack.frontend.forms.*` porque el binding de Thymeleaf (`th:field="*{ubicacion.barrio}"`) requiere mutar el objeto anidado real. No extender esas exclusiones a servicios o controladores sin justificación.

## 4. Requerimientos de UI/UX y Accesibilidad (Enunciado DDSI)
- **WCAG 2.1 AA:** Contraste adecuado, estructura semántica HTML5, atributos `aria-label` en botones de ícono, foco visible (`focus:ring-2`).
- **Targets táctiles:** Elementos clickeables en móvil ≥ `48x48px`.
- **Feedback visual:** Toda acción importante debe dar feedback no intrusivo (toast/banner/modal) e indicador de carga (`fragments/skeleton.html` o spinner vía `js/carga.js`) ante latencias > 300ms.
- **Mapas y tiempo real:** Mapas interactivos con Leaflet (`js/donaciones/mapa.js`, `js/entidadesBeneficiarias/mapa-donaciones.js`) y telemetría en vivo vía `js/camiones/grpc-camiones-client.js`.
