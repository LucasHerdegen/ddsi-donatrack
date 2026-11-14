---
sessionId: session-261103-233855-1f65
---

# Análisis e Implementación

## Overview
Análisis detallado de cómo implementar GraphQL en **servicio-donaciones**, qué endpoints conviene migrar, y cómo se vería la implementación concreta.

## Endpoints REST actuales (8 controllers)

| Controller | Endpoints | Tiene filtros? | Complejidad de filtros |
|---|---|---|---|
| `NecesidadesMaterialesController` | POST nueva, GET por entidad, PATCH aumentar | ✅ `NecesidadMaterialQueryDto` (11 campos) | **Alta** — 11 filtros hardcodeados |
| `DonacionesController` | POST, GET por id, GET segmentadas, POST transiciones, DELETE | ✅ `DonacionSegmentadaQuery` (8 campos) | **Alta** — 8 filtros + paginación |
| `DonantesController` | GET lista, GET por id, GET me, PUT me, DELETE, POST CSV | ✅ `DonanteQuery` (4 campos) | **Media** — 4 filtros + paginación |
| `EntidadBeneficiariaController` | CRUD completo + GET donaciones asignadas | ❌ Solo `razonSocial` opcional | **Baja** — 1 filtro simple |
| `CategoriasController` | GET lista, GET subcategorias por id | ❌ Sin filtros | **Nula** — lookup simple |
| `SubcategoriasController` | GET lista | ❌ Sin filtros | **Nula** — lookup simple |
| `RankingNecesidadesController` | GET por donacion, POST asignacion, POST ejecucion | ❌ Sin filtros | **Baja** — solo id |
| `HealthController` | GET health | ❌ | **Nula** — health check |

## ¿Dónde conviene GraphQL?

### ✅ Ideal para GraphQL (alta prioridad)

**1. Necesidades Materiales** — El candidato perfecto
- `NecesidadMaterialQueryDto` tiene 11 campos de filtro hardcodeados
- Los clientes necesitan combinar filtros de forma dinámica
- Selección de campos útil: un cliente puede querer solo `descripcion, cantidadSolicitada, esUrgente` sin cargar `subcategoria` completa
- **Reemplaza**: `GET /api/entidades-beneficiarias/{idEntidad}/necesidades?descripcion=x&esUrgente=true&subcategoriaId=5...`

**2. Donaciones Segmentadas** — Segundo candidato
- `DonacionSegmentadaQuery` tiene 8 campos de filtro
- Los clientes filtran por estado, año, mes, donante, categoría, subcategorías
- **Reemplaza**: `GET /api/donaciones/segmentadas?estado=ASIGNADA&anio=2024&mes=3&donanteId=10...`

**3. Donantes** — Tercer candidato
- `DonanteQuery` con 4 filtros + paginación
- **Reemplaza**: `GET /api/donantes?nombre=Juan&tipoDonante=PERSONA&page=1&size=10`

### ⚠️ GraphQL útil pero no crítico (media prioridad)

**4. Entidades Beneficiarias** — GraphQL agrega valor con relaciones
- Una query GraphQL puede traer entidad + necesidades + donaciones asignadas en una sola llamada (evita N+1 de llamadas REST)
- Ejemplo: `{ entidad(id: 1) { nombre, necesidades { descripcion, cantidadSolicitada }, donacionesAsignadas { id, estado } } }`

### ❌ No conviene GraphQL (baja prioridad)

**5. Categorías / Subcategorías** — Lookup simple, sin filtros
- `GET /api/categorias` y `GET /api/categorias/subcategorias` son listas estáticas
- GraphQL no agrega valor aquí. Mejor dejarlos como REST o incluirlos como campos anidados en otras queries GraphQL

**6. Ranking de Necesidades** — Operaciones específicas
- `POST /api/ranking/asignacion` y `POST /api/ranking/ejecucion` son mutations bien definidas
- Se pueden mover a GraphQL mutations, pero no es prioritario

**7. Health** — Dejar como REST
- Health checks no necesitan GraphQL

## Ejemplo de cómo se vería GraphQL vs REST

### REST actual (Necesidades)
```
GET /api/entidades-beneficiarias/5/necesidades?descripcion=alimento&esUrgente=true&subcategoriaId=3&page=1&size=10
```
Siempre devuelve todos los campos de `NecesidadMaterialDto`.

### GraphQL equivalente
```graphql
query {
  necesidades(entidadId: 5, filtros: { descripcion: "alimento", esUrgente: true, subcategoriaId: 3 }) {
    pagina(page: 1, size: 10) {
      id
      descripcion
      cantidadSolicitada
      esUrgente
      fecha
      subcategoria {
        nombre
      }
    }
  }
}
```
- Filtros dinámicos: el cliente elige qué filtros aplicar
- Selección de campos: solo devuelve lo que necesita (sin `cantidadRecibida`, `esRecurrente`, etc.)
- Relación anidada: `subcategoria { nombre }` sin llamada extra

### REST actual (Donaciones)
```
GET /api/donaciones/segmentadas?estado=ASIGNADA&anio=2024&mes=3&donanteId=10&subcategoriaIds=1,2,3
```

### GraphQL equivalente
```graphql
query {
  donacionesSegmentadas(filtros: { estado: ASIGNADA, anio: 2024, mes: 3, donanteId: 10, subcategoriaIds: [1, 2, 3] }) {
    id
    estado
    cantidad
    donante { nombre }
    subcategoria { nombre }
  }
}
```

## Arquitectura propuesta

```
mermaid
graph LR
  A[Cliente] -->|POST /graphql| B[API Gateway :8086]
  B -->|route /graphql| C[servicio-donaciones]
  C -->|QueryResolver| D[NecesidadMaterialService]
  C -->|QueryResolver| E[DonacionService]
  C -->|QueryResolver| F[DonanteService]
  C -->|QueryResolver| G[EntidadBeneficiariaService]
  D --> H[(MySQL)]
  E --> H
  F --> H
  G --> H
```

## Búsqueda de necesidades por características (tu pregunta)

**Sí, es posible** y de hecho la infraestructura de filtros ya existe en el backend. Lo que falta es exponer esos filtros en el frontend.

### Infraestructura existente

- `NecesidadMaterialQueryDto` ya soporta filtros por: `descripcion`, `subcategoriaId`, `subcategoriaNombre`, `esUrgente`, `esRecurrente`, `cantidadSolicitada`, `cantidadRecibida`
- `NecesidadMaterialServiceImplem.getNecesidadesPorEntidad()` ya aplica esos filtros (líneas 81-108)
- El endpoint `GET /api/entidades-beneficiarias/{idEntidad}/necesidades` acepta `@ModelAttribute NecesidadMaterialQueryDto query`

### Lo que falta implementar

**Opción 1: Buscador en la página de entidad (`/entidad/necesidades`)**
- La entidad conectada puede filtrar sus propias necesidades por descripción, urgencia, recurrencia, subcategoría
- Modificar `EntidadesBeneficiariasController.verNecesitdades()` para aceptar parámetros de filtro
- Agregar un formulario de búsqueda en el template de necesidades
- El backend ya filtra; solo hay que pasar los parámetros

**Opción 2: Buscador en la página de búsqueda de entidades (`/busqueda-entidades`)**
- Los donantes pueden buscar entidades que tengan necesidades específicas (ej: "mostrar entidades con necesidades urgentes de alimentos")
- Requiere un nuevo endpoint en `EntidadBeneficiariaController` que filtre entidades por características de sus necesidades
- Agregar campos de filtro adicionales en `busqueda.html`

**Opción 3: GraphQL como capa adicional**
- Si se quiere máxima flexibilidad para queries que combinen entidades, necesidades y donaciones en una sola llamada
- GraphQL sería aditivo a las opciones 1 y 2

## Resumen de la estrategia

1. **GraphQL será aditivo**: los endpoints REST existentes se mantienen. GraphQL se agrega como un endpoint adicional (`/graphql`)
2. **Priorizar queries con filtros**: Necesidades → Donaciones → Donantes
3. **Incluir relaciones anidadas**: GraphQL brilla al resolver `entidad → necesidades → subcategoria` en una sola query
4. **Mantener REST para**: Health, CRUD simples de categorías, import CSV, operaciones de batch
5. **Los servicios actuales no cambian**: los resolvers GraphQL llaman a los mismos servicios (`NecesidadMaterialService`, `DonacionService`, etc.)

# Delivery Steps

###   Step 1: Agregar buscador de necesidades en la página de entidad
Permitir que la entidad conectada filtre sus necesidades por características.
- Modificar `EntidadesBeneficiariasController.verNecesitdades()` para aceptar parámetros de filtro (`descripcion`, `esUrgente`, `esRecurrente`, `subcategoriaNombre`)
- Modificar `EntidadesBeneficiariasService.obtenerNecesidades()` para aceptar un `NecesidadMaterialQueryDto`
- El backend ya soporta estos filtros en `NecesidadMaterialServiceImplem.getNecesidadesPorEntidad()`
- Agregar formulario de búsqueda en el template de necesidades
- Validar que `mvn clean verify` pase

###   Step 2: Agregar buscador de necesidades en la página de búsqueda de entidades
Permitir que los donantes busquen entidades con necesidades específicas.
- Crear nuevo endpoint en `EntidadBeneficiariaController` que acepte filtros de necesidades (ej: `GET /api/entidades-beneficiarias/con-necesidades?esUrgente=true&subcategoriaId=3`)
- Implementar en `EntidadBeneficiariaService` la lógica para filtrar entidades por características de sus necesidades
- Agregar campos de filtro en `busqueda.html` del frontend
- Modificar `EntidadesController` y `EntidadesServiceImplem` para pasar los filtros
- Validar que `mvn clean verify` pase

###   Step 3 (Opcional): Configurar Spring for GraphQL en servicio-donaciones
Si se desea máxima flexibilidad para queries que combinen entidades, necesidades y donaciones.
- Agregar `spring-boot-starter-graphql` al `pom.xml` de servicio-donaciones
- Crear `src/main/resources/graphql/schema.graphqls` con los tipos básicos
- Configurar routing en `api-gateway/application.properties` para redirigir `/graphql` a servicio-donaciones
- Habilitar GraphiQL en dev: `spring.graphql.graphiql.enabled=true`
- Validar que `mvn clean verify` pase

###   Step 4 (Opcional): Implementar QueryResolver para Necesidades y Entidades
Crear resolvers GraphQL que expongan necesidades con filtros dinámicos y relaciones anidadas.
- Crear `NecesidadMaterialQueryResolver` con la query `necesidades(entidadId, filtros, pagina)`
- Mapear los filtros de `NecesidadMaterialQueryDto` a argumentos GraphQL
- Reutilizar `NecesidadMaterialService.getNecesidadesPorEntidad()`
- Incluir la relación anidada `subcategoria { id, nombre }`
- Tests unitarios del resolver