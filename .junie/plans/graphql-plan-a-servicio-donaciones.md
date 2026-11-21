---
sessionId: session-261114-184355-7v3h
---

# Requirements

## Overview & Goals

Agregar una interfaz GraphQL como **endpoint paralelo** al servicio-donaciones, exponiendo queries de lectura para donaciones segmentadas, donantes, necesidades materiales y rankings. GraphQL habilita **filtros dinámicos** y **selección de campos específicos** sin modificar la API REST existente.

## Scope

### In Scope
- Endpoint GraphQL `/graphql` en servicio-donaciones
- Queries de lectura: `donacionesSegmentadas`, `donacionSegmentada`, `donantes`, `donante`, `necesidadesPorEntidad`, `rankingsPorDonacion`
- Schema-first con archivo `.graphqls`
- Resolvers que delegan a los services existentes (`DonacionService`, `DonanteService`, `NecesidadMaterialService`, `RankingNecesidadesService`)
- Ruta en el api-gateway para exponer GraphQL
- Tests de los nuevos resolvers

### Out of Scope
- Mutations GraphQL (crear, actualizar, eliminar) — se mantienen en REST
- Modificaciones a controllers, services, repositories o DTOs existentes
- Modificaciones a tests existentes
- GraphQL para otros microservicios

## User Stories

- Como frontend developer, quiero consultar solo los campos que necesito de una donación para reducir el payload de red
- Como frontend developer, quiero filtrar donaciones por múltiples criterios (estado, donante, mes, categoría) en una sola consulta GraphQL
- Como admin, quiero consultar donantes con filtros dinámicos sin depender de los parámetros fijos de la REST API

## Functional Requirements

1. GraphQL expone queries de lectura para las 4 entidades principales
2. Los resolvers delegan 100% a los services existentes — **cero duplicación de lógica**
3. La API REST sigue funcionando sin cambios
4. GraphQL soporta field selection nativo (solo devuelve los campos que se piden)
5. GraphQL soporta filtros dinámicos vía query variables

## Non-Functional Requirements

- **Reversibilidad**: Eliminar GraphQL es borrar el paquete `graphql/`, la dependency y la ruta del gateway
- **Cero impacto en tests existentes**: Los 17 tests actuales no se modifican
- **Cero impacto en DTOs existentes**: Los DTOs actuales no se modifican
- **Cero impacto en services existentes**: Los services actuales no se modifican

# Technical Design

## Current Implementation

### Controllers y endpoints REST existentes
- `DonacionesController` (`/api/donaciones`): `POST`, `GET /{id}`, `GET /segmentadas`, `POST /segmentadas/{id}/transiciones`, `DELETE /{id}`
- `DonantesController` (`/api/donantes`): `GET`, `GET /{id}`, `GET /me`, `PUT /me`, `DELETE /{id}`, `POST /csv`
- `NecesidadesMaterialesController` (`/api/entidades-beneficiarias/{id}/necesidades`): `GET`, `POST /nueva`
- `RankingNecesidadesController` (`/api/ranking`): `GET /{id}`, `POST /asignacion`, `POST /ejecucion`

### Services existentes (sin modificar)
- `DonacionService`: `getDonacion()`, `getDonacionesSegmentadas()`, `getDonacionesByDonanteId()`, `createDonacion()`, `changeDonacionState()`, `deleteDonacionEntrante()`
- `DonanteService`: `getDonante()`, `getDonantes()`, `createDonante()`, `updateDonante()`, `deleteDonante()`, `importarDonantesCsv()`
- `NecesidadMaterialService`: `getNecesidadesPorEntidad()`, `registrarNecesidad()`, `aumentarCantidadNecesidad()`
- `RankingNecesidadesService`: `getRankingsPorDonacion()`, `getRanking()`, `asignarDonacionANecesidad()`

### DTOs existentes (sin modificar)
- `DonacionSegmentadaDto`: Lombok `@Getter`, constructor con todos los campos, devuelve `fechaIngreso`, `donante`, `descripcion`, `id`, `subcategoria`, `entidadBeneficiaria`, `cantidadItems`, `estado`, `justificacion`, `bienes`, `historialEstados`, `fotos`
- `DonanteDto`: Lombok `@Builder`, `@Getter`, `@JsonInclude(NON_NULL)`, campos: `id`, `nombre`, `apellido`, `documento`, `genero`, `ubicacion`, `razonSocial`, `rubro`, `tipoDonante`
- `NecesidadMaterialDto`: Lombok `@Builder`, `@Getter`
- `RankingNecesidadesDto`: Lombok `@Builder`, `@Getter`

### Tests existentes (sin modificar)
- 17 tests: `DonacionesControllerTest` (10 tests), `DonantesControllerTest` (10 tests), `NecesidadesMaterialesControllerTest` (8 tests), `RankingNecesidadesControllerTest` (9 tests), `DonacionServiceTest` (mockito), `DonanteServiceTest` (integration), `NecesidadMaterialServiceTest` (mockito), `RankingNecesidadesServiceTest` (mockito)
- Los controller tests usan `@WebMvcTest` con `@MockitoBean` para los services
- Los service tests usan `@ExtendWith(MockitoExtension.class)` o `@SpringBootTest`

### Gateway
- `routes[4]` mapea `/api/donaciones/**`, `/api/donantes/**`, `/api/categorias/**`, `/api/subcategorias/**`, `/api/entidades-beneficiarias/**`, `/api/rankings/**` a `lb://servicio-donaciones`

## Key Decisions

### 1. GraphQL como endpoint paralelo (no reemplaza REST)
GraphQL vive en `/graphql` dentro del mismo servicio. La REST API no se toca. Esto garantiza que si se elimina GraphQL, todo vuelve al estado anterior sin cambios en la lógica de negocio.

### 2. Schema-first con `.graphqls`
El schema se define en `graphql/schema/donaciones.graphqls` — esto facilita la documentación y el descubrimiento de la API. Los tipos GraphQL se mapean a los DTOs existentes.

### 3. Resolvers delegan a services existentes
Cada resolver inyecta el service correspondiente y delega directamente. No se duplica lógica de negocio, validaciones ni consultas JPA.

### 4. Solo queries de lectura
Las mutations (crear, actualizar, eliminar) se mantienen en REST porque requieren validación `@Valid`, autenticación JWT con roles, y lógica compleja que ya está probada en los controllers.

### 5. DTOs existentes como tipos GraphQL
Spring GraphQL expone automáticamente los getters de los DTOs como campos GraphQL. No se crean nuevos DTOs — se reutilizan `DonacionSegmentadaDto`, `DonanteDto`, etc. Esto significa que GraphQL field selection funciona a nivel de respuesta JSON (solo se serializan los campos pedidos), pero internamente se carga todo desde JPA. Es un trade-off aceptable para la fase 1.

### 6. Sin autenticación JWT en GraphQL (fase 1)
Las queries de lectura no requieren autenticación en GraphQL porque los endpoints REST equivalentes tampoco la requieren para las consultas públicas. Los endpoints que requieren rol ADMIN (transiciones, asignaciones) se mantienen en REST.

## Proposed Changes

### Archivos nuevos
1. `pom.xml` — agregar `spring-boot-starter-graphql` dependency
2. `src/main/resources/graphql/schema/donaciones.graphqls` — schema GraphQL con tipos y queries
3. `src/main/java/.../graphql/DonacionQueryResolver.java` — resolvers para donaciones
4. `src/main/java/.../graphql/DonanteQueryResolver.java` — resolvers para donantes
5. `src/main/java/.../graphql/NecesidadMaterialQueryResolver.java` — resolvers para necesidades
6. `src/main/java/.../graphql/RankingQueryResolver.java` — resolvers para rankings
7. `src/test/java/.../graphql/DonacionQueryResolverTest.java` — tests de resolvers
8. `src/test/java/.../graphql/DonanteQueryResolverTest.java` — tests de resolvers
9. `api-gateway/src/main/resources/application.properties` — nueva ruta GraphQL

### Archivos modificados
- **Ningún archivo de source se modifica** — solo se agregan archivos nuevos y se agrega 1 dependency al pom.xml
- `api-gateway/src/main/resources/application.properties` — se agrega 1 línea de ruta

## File Structure

```
servicio-donaciones/
├── pom.xml (agregar spring-boot-starter-graphql)
├── src/main/java/com/donatrack/serviciodonaciones/
│   └── graphql/                          # NUEVO paquete
│       ├── DonacionQueryResolver.java    # Queries: donacionesSegmentadas, donacionSegmentada
│       ├── DonanteQueryResolver.java     # Queries: donantes, donante
│       ├── NecesidadMaterialQueryResolver.java  # Queries: necesidadesPorEntidad
│       └── RankingQueryResolver.java     # Queries: rankingsPorDonacion
├── src/main/resources/
│   └── graphql/schema/
│       └── donaciones.graphqls           # Schema GraphQL
└── src/test/java/com/donatrack/serviciodonaciones/
    └── graphql/                          # NUEVO paquete de tests
        ├── DonacionQueryResolverTest.java
        └── DonanteQueryResolverTest.java

api-gateway/
└── src/main/resources/
    └── application.properties            # Agregar ruta GraphQL
```

## Architecture Diagram

``` mermaid
graph LR
  subgraph "Cliente"
    C[Frontend / GraphQL Client]
  end

  subgraph "api-gateway"
    G[Spring Cloud Gateway
       /api/graphql-donaciones/**
       -> lb://servicio-donaciones/graphql]
  end

  subgraph "servicio-donaciones"
    subgraph "graphql/ (NUEVO)"
      DQR[DonacionQueryResolver]
      DnQR[DonanteQueryResolver]
      NQR[NecesidadQueryResolver]
      RQR[RankingQueryResolver]
    end
    subgraph "services/ (EXISTENTE, sin cambios)"
      DS[DonacionService]
      DnS[DonanteService]
      NS[NecesidadMaterialService]
      RS[RankingNecesidadesService]
    end
    subgraph "dtos/ (EXISTENTE, sin cambios)"
      DSD[DonacionSegmentadaDto]
      DnD[DonanteDto]
      ND[NecesidadMaterialDto]
      RD[RankingNecesidadesDto]
    end
  end

  C --> G
  G --> DQR & DnQR & NQR & RQR
  DQR --> DS
  DnQR --> DnS
  NQR --> NS
  RQR --> RS
  DS -.-> DSD
  DnS -.-> DnD
  NS -.-> ND
  RS -.-> RD
```

## Data Models / Contracts

### Schema GraphQL (`donaciones.graphqls`)

```

# Queries principales

type Query {
  donacionesSegmentadas(
    estado: String,
    donanteId: ID,
    anio: Int,
    mes: Int,
    categoriaId: ID,
    subcategoriaIds: [ID],
    page: Int,
    size: Int
  ): DonacionSegmentadaPage!

  donacionSegmentada(id: ID!): DonacionSegmentada

  donantes(
    nombre: String,
    apellido: String,
    tipoDonante: String,
    page: Int,
    size: Int
  ): DonantePage!

  donante(id: ID!): Donante

  necesidadesPorEntidad(
    entidadId: ID!,
    esUrgente: Boolean,
    esRecurrente: Boolean,
    page: Int,
    size: Int
  ): [NecesidadMaterial!]!

  rankingsPorDonacion(donacionId: ID!): [RankingNecesidades!]
}

# Tipos basados en DTOs existentes

# Spring GraphQL los expone automáticamente desde los getters de los DTOs

type DonacionSegmentada {
  id: ID!
  fechaIngreso: LocalDate!
  descripcion: String
  estado: String!
  cantidadItems: Int!
  donante: Donante
  subcategoria: Subcategoria
  entidadBeneficiaria: EntidadBeneficiaria
  bienes: [Bien]
  historialEstados: [RegistroEstado]
  fotos: [String]
  justificacion: String
}

type DonacionSegmentadaPage {
  content: [DonacionSegmentada!]!
  totalElements: Long!
  totalPages: Int!
  number: Int!
  size: Int!
}

type Donante {
  id: ID!
  nombre: String
  apellido: String
  documento: Long
  genero: String
  tipoDonante: String
  razonSocial: String
  rubro: String
  ubicacion: Ubicacion
}

type DonantePage {
  content: [Donante!]!
  totalElements: Long!
  totalPages: Int!
  number: Int!
  size: Int!
}

type NecesidadMaterial {
  id: ID!
  descripcion: String!
  cantidadSolicitada: Int!
  cantidadRecibida: Int!
  esUrgente: Boolean!
  esRecurrente: Boolean!
  subcategoria: SubcategoriaRef
}

type RankingNecesidades {
  id: ID!
  # ... campos del DTO existente
}
```

### Signaturas de Resolvers

```java
// DonacionQueryResolver
@QueryMapping
public Page<DonacionSegmentadaDto> donacionesSegmentadas(
    @Argument(required = false) String estado,
    @Argument(required = false) Long donanteId,
    @Argument(required = false) Integer anio,
    @Argument(required = false) Integer mes,
    @Argument(required = false) Long categoriaId,
    @Argument(required = false) List<Long> subcategoriaIds,
    @Argument(required = false) Integer page,
    @Argument(required = false) Integer size
) {
    // Construye DonacionSegmentadaQuery y delega a donacionService
    DonacionSegmentadaQuery query = new DonacionSegmentadaQuery(...);
    return donacionService.getDonacionesSegmentadas(query);
}

@QueryMapping
public DonacionSegmentadaDto donacionSegmentada(@Argument Long id) {
    return donacionService.getDonacion(id); // devuelve DonacionEntranteDto
}

// DonanteQueryResolver
@QueryMapping
public Page<DonanteDto> donantes(
    @Argument(required = false) String nombre,
    @Argument(required = false) String apellido,
    @Argument(required = false) String tipoDonante,
    @Argument(required = false) Integer page,
    @Argument(required = false) Integer size
) {
    DonanteQuery query = new DonanteQuery(...);
    return donanteService.getDonantes(query);
}

@QueryMapping
public DonanteDto donante(@Argument Long id) {
    return donanteService.getDonante(id);
}
```

## Risks

### 1. GraphQL expone todos los campos de los DTOs
**Riesgo**: Los DTOs actuales exponen todos los campos; GraphQL field selection solo filtra en la serialización JSON, no en la consulta JPA.
**Mitigación**: Aceptable para fase 1. Si se necesita optimizar, se pueden agregar projections JPA en una fase futura sin romper la API.

### 2. Conflictos de nombres entre tipos GraphQL y REST
**Riesgo**: Los tipos GraphQL usan los mismos nombres que los DTOs REST.
**Mitigación**: No hay conflicto porque GraphQL y REST son endpoints diferentes (`/graphql` vs `/api/**`).

### 3. Tests de resolvers pueden interferir con tests existentes
**Riesgo**: Los nuevos tests de GraphQL usan `@WebMvcTest` y podrían cargar el contexto de Spring de forma conflictiva.
**Mitigación**: Los tests de resolver se escriben con `@GraphQlTest` (Spring Boot 3.4) que aísla el contexto GraphQL sin cargar los controllers REST.

### 4. spring-boot-starter-graphql agrega dependencias transitivas
**Riesgo**: Conflictos de versiones con dependencias existentes.
**Mitigación**: Spring Boot 3.4 gestiona las versiones de GraphQL automáticamente; se usa la versión gestionada por el BOM del parent pom.

### 5. Eliminación futura
**Riesgo**: Si se elimina GraphQL, hay que recordar borrar 4 archivos resolver, 1 schema, 2 tests, 1 dependency y 1 ruta del gateway.
**Mitigación**: Todo está encapsulado en el paquete `graphql/` — borrarlo es una operación atómica. Se documenta en un comentario del pom.xml.

# Testing

## Validation Approach

Los tests existentes **no se modifican**. Se agregan nuevos tests específicos para los resolvers GraphQL usando `@GraphQlTest` de Spring Boot 3.4, que aísla el contexto GraphQL sin cargar los controllers REST.

## Key Scenarios

### DonacionQueryResolverTest
- `donacionesSegmentadas_SinFiltros_RetornaPagina`: Query sin filtros devuelve página con contenido
- `donacionesSegmentadas_ConEstadoFiltro_RetornaFiltrado`: Query con `estado=EN_DEPOSITO` filtra correctamente
- `donacionesSegmentadas_ConDonanteId_RetornaSoloDonante`: Query con `donanteId=1` devuelve solo donaciones de ese donante
- `donacionSegmentada_Existente_RetornaDto`: Query por ID devuelve la donación correcta
- `donacionSegmentada_NoExistente_LanzaExcepcion`: Query por ID inexistente lanza `DonacionNullException`

### DonanteQueryResolverTest
- `donantes_SinFiltros_RetornaPagina`: Query sin filtros devuelve página
- `donantes_ConNombreFiltro_RetornaFiltrado`: Query con `nombre=Luc` filtra correctamente
- `donante_Existente_RetornaDto`: Query por ID devuelve el donante correcto
- `donante_NoExistente_LanzaExcepcion`: Query por ID inexistente lanza `DonanteNullException`

### NecesidadMaterialQueryResolverTest
- `necesidadesPorEntidad_RetornaLista`: Query devuelve necesidades de la entidad
- `necesidadesPorEntidad_ConUrgenteFiltro_RetornaFiltrado`: Query con `esUrgente=true` filtra

### RankingQueryResolverTest
- `rankingsPorDonacion_RetornaLista`: Query devuelve rankings para la donación

## Edge Cases

- Query GraphQL con parámetros nulos → se comporta igual que la REST API sin filtros
- Query GraphQL con ID inexistente → lanza la misma excepción que el service (`DonanteNullException`, `DonacionNullException`)
- Query GraphQL con paginación inválida (page < 0) → se delega a Spring Data que maneja el default
- Los resolvers no validan roles JWT → las mutations que requieren rol ADMIN se mantienen en REST

## Test Changes

- **Tests existentes**: Ninguno se modifica. Los 17 tests actuales siguen funcionando sin cambios.
- **Tests nuevos**: 4 archivos de test para los resolvers GraphQL, usando `@GraphQlTest` con `@MockitoBean` para los services.
- **Total tests después**: ~25 tests (17 existentes + ~8 nuevos)

# Delivery Steps

### ✓ Step 1: Agregar dependency y schema GraphQL
Agregar `spring-boot-starter-graphql` al pom.xml y crear el schema `.graphqls` con los tipos y queries.
- Agregar dependency `spring-boot-starter-graphql` en `servicio-donaciones/pom.xml` (sin versión, gestionada por Spring Boot BOM)
- Crear `src/main/resources/graphql/schema/donaciones.graphqls` con:
  - `type Query` con: `donacionesSegmentadas`, `donacionSegmentada`, `donantes`, `donante`, `necesidadesPorEntidad`, `rankingsPorDonacion`
  - Tipos GraphQL que mapean a los DTOs existentes: `DonacionSegmentada`, `Donante`, `NecesidadMaterial`, `RankingNecesidades`
  - Tipos de página: `DonacionSegmentadaPage`, `DonantePage`
  - Tipos auxiliares: `Subcategoria`, `EntidadBeneficiaria`, `Bien`, `RegistroEstado`, `Ubicacion`, `SubcategoriaRef`
- Verificar que `mvn compile` compila sin errores y que no hay conflictos de dependencias

### ✓ Step 2: Implementar resolvers de Donaciones y Donantes
Crear los resolvers que delegan a los services existentes para donaciones y donantes.
- Crear paquete `graphql/` en `src/main/java/com/donatrack/serviciodonaciones/`
- Crear `DonacionQueryResolver.java`:
  - Inyecta `DonacionService`
  - `donacionesSegmentadas()`: construye `DonacionSegmentadaQuery` desde los argumentos GraphQL y delega a `donacionService.getDonacionesSegmentadas(query)`
  - `donacionSegmentada(id)`: delega a `donacionService.getDonacion(id)`
- Crear `DonanteQueryResolver.java`:
  - Inyecta `DonanteService`
  - `donantes()`: construye `DonanteQuery` desde los argumentos y delega a `donanteService.getDonantes(query)`
  - `donante(id)`: delega a `donanteService.getDonante(id)`
- Crear tests con `@GraphQlTest`:
  - `DonacionQueryResolverTest.java`: 5 tests (sin filtros, con estado, con donanteId, por ID existente, por ID inexistente)
  - `DonanteQueryResolverTest.java`: 4 tests (sin filtros, con nombre, por ID existente, por ID inexistente)
- Ejecutar `mvn test` para verificar que los tests nuevos pasan y los 17 tests existentes siguen pasando

### ✓ Step 3: Implementar resolvers de Necesidades y Rankings
Crear los resolvers para necesidades materiales y rankings, completando la cobertura GraphQL.
- Crear `NecesidadMaterialQueryResolver.java`:
  - Inyecta `NecesidadMaterialService`
  - `necesidadesPorEntidad(entidadId, esUrgente, esRecurrente, page, size)`: construye `NecesidadMaterialQueryDto` y delega a `necesidadMaterialService.getNecesidadesPorEntidad()`
- Crear `RankingQueryResolver.java`:
  - Inyecta `RankingNecesidadesService`
  - `rankingsPorDonacion(donacionId)`: delega a `rankingService.getRankingsPorDonacion()`
- Crear tests con `@GraphQlTest`:
  - `NecesidadMaterialQueryResolverTest.java`: 2 tests (lista, con filtro urgente)
  - `RankingQueryResolverTest.java`: 1 test (lista por donación)
- Ejecutar `mvn test` para verificar todos los tests (17 existentes + ~8 nuevos = ~25 tests)