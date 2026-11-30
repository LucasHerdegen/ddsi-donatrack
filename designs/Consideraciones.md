# Consideraciones de Diseño y Arquitectura - Servicio de Donaciones

A continuación se detallan las decisiones arquitectónicas y de diseño tomadas para el modelado del dominio, reflejando las implementaciones definitivas.

---

## Autenticación y Registro de Usuarios
- **Login Unificado:** El login es el mismo para todos los actores del sistema. Los roles se definen posteriormente por los administradores. Existe una página de registro (Register) separada.
- **Registro:** Las personas se registran en la plataforma y los administradores se encargan de gestionarlas. Adicionalmente, el administrador tiene la potestad de registrar personas donantes manualmente si llegan al depósito.

---

## Modelado de Donantes (Single Table Strategy)
Se ha decidido unificar a los donantes (tanto Humanos como Jurídicos) en una **única clase concreta `Donante`**.
- **Justificación:** Esta decisión prioriza la simplicidad y facilita la persistencia al evitar jerarquías complejas y *Joins* en la base de datos (estrategia *Single Table*). 
- **Campos opcionales:** La clase posee un atributo `tipo: TipoDonante`. Dependiendo del tipo de donante, ciertos campos quedarán nulos (ej. si es empresa, no usa `apellido`; si es persona, no usa `razonSocial`).
- **Representantes de Organizaciones:** Para el caso de las organizaciones (Persona Jurídica), los atributos de `nombre` y `apellido` se reutilizan para almacenar los datos del representante legal o persona a cargo.

---

## Medios de Contacto y Notificaciones
Se ha decidido **eliminar los datos de contacto** del dominio del Servicio de Donaciones.
- **Justificación (Microservicios):** El único dominio que activamente necesita contactar al usuario es el **Servicio de Notificaciones**. Por ende, los correos electrónicos y teléfonos pasan a ser responsabilidad de dicho servicio.
- **Integración:** El Servicio de Donaciones operará únicamente con los identificadores (`id`) de los donantes y entidades. Cuando ocurre un evento que requiere notificación (ej. "Donación asignada"), Donaciones emite un evento asincrónico a una cola de mensajes incluyendo el `id` pertinente, y es el Servicio de Notificaciones el responsable de cruzar ese `id` con sus registros de contacto y ejecutar el envío.

---

## Modelado de Bienes y Caducidad
Se descartó el uso de interfaces o herencia para los bienes perecederos/usados.
- Se implementaron atributos directos en la clase `Bien`:
  - `perecedero: bool`
  - `esNuevo: bool`
  - `fechaVencimiento: Date`
- **Justificación:** Mantiene la clase `Bien` simple y fácil de persistir sin necesidad de polimorfismo.

---

## Categorías y Subcategorías
El diseño adoptado establece que:
- El `Bien` conoce a su `SubCategoria`.
- La `SubCategoria` conoce a la `Categoria` principal a la que pertenece.
Esto evita relaciones bidireccionales complejas y centraliza la tipificación en la unidad mínima de asignación (la subcategoría).

---

## Donaciones y Segmentación
Se utiliza el **SegmentadorDonaciones** (antiguo FactoryDonacion) para dividir una donación masiva en múltiples donaciones.
- **Decisión:** La donación entrante se segmenta agrupadamente por productos de la misma subcategoría. 
- Cada `DonacionSegmentada` conoce a su `SubCategoria` resultante porque los bienes que contiene comparten todos la misma. Esto reduce el acoplamiento y facilita la lógica del algoritmo de *matchmaking*.

---

## Máquina de Estados para Donaciones
Se reemplazó el Patrón State polimórfico por una **Máquina de Estados configurada**.
- La clase `EstadoDonacion` contiene un enumerador con su tipo actual y una lista de los estados posibles a los que puede transicionar (`posiblesEstados`).
- **Justificación:** Validado por la cátedra, dado que no existen lógicas de negocio con side-effects intrínsecos que deban ejecutarse internamente *dentro* del cambio de estado. Simplifica la trazabilidad.

---

## Necesidades Materiales
Se optó por no utilizar herencia para diferenciar tipos de necesidades.
- La clase `NecesidadMaterial` se maneja con booleanos: `esRecurrente: bool` y `esUrgente: bool`.
- Cuenta con los atributos de seguimiento `cantidadRequerida` y `cantidadRecibida` para calcular si se ha logrado satisfacer completamente según lo especificado.

---

## Ubicación y Geocoding
- Se extrajo el concepto de direcciones a una clase `Ubicacion`.
- Esta clase cuenta con `latitud`, `longitud`, `barrio` y `direccion` (calle y altura).
- **Justificación:** Al guardar la dirección física cacheada junto a las coordenadas geográficas, se evitan llamadas constantes (Reverse Geocoding) a la API de mapas cada vez que un repartidor del Servicio de Logística necesita ver el destino, ahorrando tiempo y costos operativos.