---
sessionId: session-261103-230036-1l90
---

# Technical Design

### Implementación actual relevante

#### Arquitectura de comunicación Frontend → Servicios
- El frontend usa un `RestClient` configurado en `RestClientConfig.java` con base URL `${api.base-url}` (apunta al API Gateway).
- El JWT se propaga automáticamente desde la sesión HTTP hacia las llamadas REST.
- Pattern usado: Controller → Service Interface → Service Implementation (RestClient) → Backend Service.

#### Integración 1: Mapa de donaciones en tránsito

**Archivos clave:**
- `servicio-logistica/.../controllers/TelemetriaController.java` — endpoint `GET /api/telemetria/seguimiento/{entregaId}`
- `servicio-logistica/.../dtos/coordenadas/SeguimientoDto.java` — respuesta con entregaId, camionId, patente, latitud, longitud, ultimaActualizacion
- `frontend/.../services/implems/EntidadesBeneficiariasServiceImplem.java` — `obternerCoordenadas()` y `obtenerCoordenadas()`
- `frontend/.../dto/vistas/CoordenadasDto.java` — DTO de vista para el mapa
- `frontend/.../dto/api/logistica/SeguimientoApiResponse.java` — DTO de API para seguimiento

**Flujo actual (ya funcional):**
```
EntidadesBeneficiariasController.verMapa()
  → EntidadesBeneficiariasServiceImplem.obternerCoordenadas(idEntidad)
    → obtenerDonaciones(idEntidad) [filtra "En traslado"]
    → para cada donación: obtenerCoordenadas(idDonacion)
      → GET /api/telemetria/seguimiento/{idEntrega}
      → SeguimientoApiResponse → CoordenadasDto
  → vista mapa-donaciones.html
```

**Decisión:** No se creará un nuevo endpoint en logística. El endpoint `GET /api/telemetria/seguimiento/{entregaId}` ya es usado por la vista del donante (`DonacionesServiceImplem.mapearDonacionConTelemetria()`) y funciona correctamente porque los IDs de donante y entidad beneficiaria son indiferentes en la base de datos (`Entrega` tiene ambos campos: `entidadBeneficiariaId` y `donanteId`). El flujo actual ya funciona sin cambios en el servicio de logística.

#### Integración 2: Crear necesidad en entidad beneficiaria

**Archivos clave:**
- `frontend/.../controllers/EntidadesBeneficiariasController.java` — `crearNecesidad()` (líneas 211-241)
- `frontend/.../services/EntidadesBeneficiariasService.java` — interfaz `crearNecesidad()`
- `frontend/.../services/implems/EntidadesBeneficiariasServiceImplem.java` — `crearNecesidad()` (comentado, líneas 64-73)
- `frontend/.../forms/NecesidadForm.java` — formulario actual
- `servicio-donaciones/.../controllers/NecesidadesMaterialesController.java` — endpoint `POST /api/entidades-beneficiarias/{idEntidad}/necesidades/nueva`
- `servicio-donaciones/.../dtos/necesidades/NecesidadMaterialRequestDto.java` — DTO esperado por el servicio

**Flujo actual (rotto):**
```
EntidadesBeneficiariasController.crearNecesidad()
  → construye NecesidadDto desde NecesidadForm
  → entidadesService.crearNecesidad(necesidadDto, id) [NO HACE NADA]
  → redirect:/entidad/necesidades
```

**Flujo propuesto:**
```
EntidadesBeneficiariasController.crearNecesidad()
  → construye NecesidadMaterialRequestDto desde NecesidadForm
  → entidadesService.crearNecesidad(requestDto, idEntidad)
    → POST /api/entidades-beneficiarias/{idEntidad}/necesidades/nueva
      → servicio-donaciones.NecesidadesMaterialesController.registrarNecesidad()
  → redirect:/entidad/necesidades
```

#### Vista de necesidades — Cambios UI

**Archivos clave:**
- `frontend/.../templates/entidadBeneficiaria/fragments/necesidades.html` — tarjetas de necesidades
- `frontend/.../dto/vistas/NecesidadDto.java` — DTO de vista
- `servicio-donaciones/.../dtos/necesidades/NecesidadMaterialDto.java` — DTO del servicio con `cantidadSolicitada` y `cantidadRecibida`

**Cambios propuestos:**
1. **Eliminar botón eliminar** de la tarjeta de necesidad.
2. **Modificar botón "Modificar"** para que redirija a un formulario simplificado que solo permita aumentar la cantidad de la necesidad.
3. **Agregar porcentaje de avance** en la tarjeta: calcular `(cantidadRecibida / cantidadSolicitada) * 100` y mostrarlo con una barra de progreso y label "Porcentaje completada".

### Proposed Changes

#### Cambio 1: Agregar campo `cantidadSolicitada` al formulario de creación
- Modificar `NecesidadForm.java`: agregar `private int cantidadSolicitada = 1;` con validación `@Min(1)`.
- Modificar `formulario-necesidades.html`: agregar campo de input numérico para cantidad solicitada.

#### Cambio 2: Descomentar y adaptar `crearNecesidad` en el Service
- Modificar `EntidadesBeneficiariasService.java`: cambiar firma a `void crearNecesidad(NecesidadMaterialRequestDto dto, Long idEntidad)`.
- Modificar `EntidadesBeneficiariasServiceImplem.java`: descomentar y adaptar la llamada REST para enviar `NecesidadMaterialRequestDto` al endpoint `POST /api/entidades-beneficiarias/{idEntidad}/necesidades/nueva`.
- Modificar `EntidadesBeneficiariasController.java`: construir `NecesidadMaterialRequestDto` en lugar de `NecesidadDto` en `crearNecesidad()`.

#### Cambio 3: Agregar `cantidadSolicitada` al `NecesidadDto` de vista
- Modificar `NecesidadDto.java`: agregar `int cantidadSolicitada` al record.
- El `NecesidadMaterialDto` del servicio de donaciones ya devuelve ambos campos (`cantidadSolicitada` y `cantidadRecibida`), por lo que el mapeo automático de Jackson los incluirá.

#### Cambio 4: Eliminar botón eliminar de la tarjeta de necesidad
- Modificar `necesidades.html`: eliminar el formulario y botón de eliminar (líneas 91-100).

#### Cambio 5: Modificar botón "Modificar" para solo aumentar cantidad
- Modificar `necesidades.html`: cambiar el enlace "Modificar" para que redirija a un formulario simplificado.
- Modificar `formulario-necesidades.html`: agregar un modo "aumentar-cantidad" que muestre solo el campo de cantidad (con el valor actual prellenado) y los campos ocultos necesarios.
- Modificar `EntidadesBeneficiariasController.java`: agregar endpoint GET para el formulario de aumentar cantidad y endpoint POST para procesarlo.
- Modificar `EntidadesBeneficiariasService.java` y `EntidadesBeneficiariasServiceImplem.java`: agregar método `aumentarCantidadNecesidad(Long idNecesidad, Long idEntidad, int nuevaCantidad)`.
- Agregar endpoint `PATCH` en `NecesidadesMaterialesController.java` del servicio de donaciones para actualizar solo la cantidad.

#### Cambio 6: Agregar porcentaje de avance a la tarjeta de necesidad
- Modificar `necesidades.html`: agregar una barra de progreso y label "Porcentaje completada" que calcule `(cantidadRecibida / cantidadSolicitada) * 100`.
- Usar Thymeleaf para calcular el porcentaje: `${(necesidad.cantidadRecibida * 100) / necesidad.cantidadSolicitada}`.
- Agregar una barra de progreso visual con Tailwind CSS.

### Data Models / Contracts

#### NecesidadMaterialRequestDto (ya existe en servicio-donaciones)
```
POST /api/entidades-beneficiarias/{idEntidad}/necesidades/nueva
Body: {
  "nombre": "string",
  "descripcion": "string",
  "subcategoria": { "id": Long, "nombre": "string" },
  "cantidadSolicitada": int,
  "esUrgente": boolean,
  "esRecurrente": boolean,
  "fecha": "LocalDate" (optional)
}
```

#### NecesidadMaterialDto (respuesta del servicio-donaciones)
```
GET /api/entidades-beneficiarias/{idEntidad}/necesidades
Response: {
  "id": Long,
  "nombre": "string",
  "descripcion": "string",
  "subCategoria": { "id": Long, "nombre": "string" },
  "cantidadSolicitada": int,
  "cantidadRecibida": int,
  "esUrgente": boolean,
  "esRecurrente": boolean,
  "fechaCreacion": "LocalDate"
}
```

#### NecesidadDto (frontend, modificado)
```
Record NecesidadDto(
  Long id,
  String nombre,
  String descripcion,
  int cantidadRecibida,
  int cantidadSolicitada,  // NUEVO
  boolean esUrgente,
  LocalDate fechaCreacion,
  SubcategoriDto subCategoria,
  boolean esRecurrente
)
```

#### PATCH para aumentar cantidad (nuevo endpoint en servicio-donaciones)
```
PATCH /api/entidades-beneficiarias/{idEntidad}/necesidades/{idNecesidad}/aumentar-cantidad
Body: { "cantidadSolicitada": int }
```

# Delivery Steps

### ✓ Step 1: Integración 2: Conectar botón 'agregar necesidad' con servicio de donaciones
Descomentar y adaptar la llamada REST para crear necesidades en el servicio de donaciones.
- Agregar campo `cantidadSolicitada` con validación `@Min(1)` a `NecesidadForm.java`.
- Actualizar `formulario-necesidades.html` para incluir el campo de cantidad solicitada en el modo "crear".
- Modificar `EntidadesBeneficiariasService.java` para cambiar la firma de `crearNecesidad` a aceptar `NecesidadMaterialRequestDto`.
- Descomentar y adaptar `crearNecesidad()` en `EntidadesBeneficiariasServiceImplem.java` para enviar `NecesidadMaterialRequestDto` al endpoint `POST /api/entidades-beneficiarias/{idEntidad}/necesidades/nueva`.
- Actualizar `EntidadesBeneficiariasController.crearNecesidad()` para construir el DTO correcto con `cantidadSolicitada`.
- Agregar `cantidadSolicitada` al `NecesidadDto` de vista para que el servicio de donaciones lo mapee correctamente.

### ✓ Step 2: Modificar vista de necesidades — eliminar botón eliminar y agregar porcentaje de avance
Actualizar la tarjeta de necesidad en `necesidades.html`.
- Eliminar el formulario y botón de eliminar (líneas 91-100 de `necesidades.html`).
- Agregar barra de progreso visual con Tailwind CSS que muestre el porcentaje de avance.
- Calcular porcentaje con Thymeleaf: `${(necesidad.cantidadRecibida * 100) / necesidad.cantidadSolicitada}`.
- Agregar label "Porcentaje completada" junto a la barra de progreso.
- Mostrar también los valores numéricos: `${necesidad.cantidadRecibida} / ${necesidad.cantidadSolicitada}`.

### ✓ Step 3: Modificar botón "Modificar" para solo aumentar cantidad
Implementar un formulario simplificado para aumentar la cantidad de una necesidad.
- Agregar endpoint `PATCH /api/entidades-beneficiarias/{idEntidad}/necesidades/{idNecesidad}/aumentar-cantidad` en `NecesidadesMaterialesController.java` del servicio de donaciones.
- Agregar método `aumentarCantidadNecesidad` en `NecesidadMaterialService` del servicio de donaciones.
- Agregar método `aumentarCantidadNecesidad` en `EntidadesBeneficiariasService.java` y su implementación en `EntidadesBeneficiariasServiceImplem.java`.
- Modificar `necesidades.html`: cambiar el enlace "Modificar" para redirigir a `/entidad/necesidades/{id}/aumentar-cantidad`.
- Agregar endpoints GET y POST en `EntidadesBeneficiariasController.java` para el formulario de aumentar cantidad.
- Modificar `formulario-necesidades.html` para soportar un modo "aumentar-cantidad" que muestre solo el campo de cantidad prellenado con el valor actual.