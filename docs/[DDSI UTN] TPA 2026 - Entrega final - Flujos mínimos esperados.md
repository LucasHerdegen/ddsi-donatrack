  
***DonaTrack \- Flujos mínimos esperados***

# ***Consideraciones Generales***

* **Independencia de datos de prueba:** Cada flujo debe poder ejecutarse con sus propios datos de prueba precargados, evitando que una falla en un flujo bloquee la demostración de los siguientes.  
* **Roles y Actores:** cada caso tiene un actor protagonista visible (por ejemplo: Persona Administradora, Persona Donante, Entidad Beneficiaria o Chofer).  
* **Notificaciones:** en cada acción que lo amerite, se debe evidenciar el envío y la llegada de las notificaciones pertinentes hacia los actores involucrados (por ejemplo: mediante correo electrónico, SMS o mensajería instantánea).  
* **Configuración de tareas programadas:** aquellos procesos diseñados para ejecutarse en horarios de baja carga o con periodicidad diferida pueden configurarse con intervalos de tiempo reducidos para la presentación final (por ejemplo: cada 1 o 2 minutos) o, en su defecto, contar con un mecanismo de ejecución manual/a demanda para poder visualizarlos en vivo sin esperas.  
* **Dinámica de presentación**: cada integrante del equipo deberá asumir y explicar **al menos un flujo completo** durante la defensa.

# ***Parte I: Flujos Principales (Caminos Felices)***

## ***Flujo 1: Migración masiva de Personas Donantes y primer acceso al sistema***

**Actor(es) Protagonista(s):**

* Persona Administradora  
* Persona Donante

**Precondiciones:**

* Persona Administradora autenticada en el sistema.  
* Archivo CSV con más de 10.000 registros preparado para la carga.

**Acciones:**

1. La Persona Administradora carga el archivo CSV desde el panel correspondiente.  
2. El sistema procesa la información, actualizando las Personas Donantes existentes y dando de alta a los nuevos usuarios.  
3. El sistema envía automáticamente las credenciales de acceso a la nueva Persona Donante (por ejemplo: mediante correo electrónico de bienvenida).  
4. La Persona Donante utiliza dichas credenciales para ingresar por primera vez a la plataforma y accede a su panel principal.  
   

**Resultados esperados:**

* Procesamiento exitoso de la totalidad de los datos sin degradación del servicio ni errores por tiempo de espera.  
* Recepción de credenciales por parte del usuario.  
* Inicio de sesión exitoso de la nueva Persona Donante con su perfil debidamente cargado.

## 

## ***Flujo 2: Declaración de necesidades por Entidad Beneficiaria***

**Actor(es) Protagonista(s):**

* Entidad Beneficiaria

**Precondiciones:**

* Entidad Beneficiaria registrada y autenticada en el sistema.

**Acciones:**

1. La Entidad accede al formulario de carga de necesidades materiales.  
2. Registra una **necesidad extraordinaria** indicando subcategoría, cantidad y motivo (por ejemplo: subcategoría sillas, cantidad 30 unidades, por motivo de una inundación en el comedor).  
3. Registra una **necesidad recurrente** indicando subcategoría, cantidad y periodicidad (por ejemplo: subcategoría fideos secos, cantidad 100 paquetes, con periodicidad semanal).  
4. Consulta el listado de necesidades de su organización y verifica su estado inicial (por ejemplo: con un porcentaje de cobertura de 0%).

**Resultados esperados:**

* Ambas necesidades están registradas correctamente en el sistema.  
* Visualización clara de la subcategoría como unidad de medida y de los criterios temporales asociados.  
* Se deben evidenciar las diferencias entre ambos tipos de necesidades: la necesidad extraordinaria concluye definitivamente al cubrirse la cantidad total solicitada, mientras que la necesidad recurrente renueva automáticamente su demanda al iniciar cada nuevo período establecido (por ejemplo: demandando nuevamente la cantidad objetivo cada semana o mes).

## ***Flujo 3: Recepción y segmentación automática de donaciones en depósito***

**Actor(es) Protagonista(s):**

* Persona Administradora

**Precondiciones:**

* Persona Administradora autenticada en la sede/depósito.  
* Persona Donante previamente registrada en el sistema.

**Acciones:**

1. La Persona Administradora inicia la recepción de una donación a nombre de la Persona Donante correspondiente.  
2. Carga en un único formulario un lote variado de bienes (por ejemplo: 6 sillas usadas, 1 mesa nueva, 100 paquetes de fideos no perecederos y 50 latas de conserva con fecha de vencimiento futura).  
3. Adjunta una fotografía a uno de los bienes cargados.  
4. Confirma la recepción en depósito.

**Resultados esperados:**

* El sistema aplica la segmentación automática: agrupa y divide el lote en donaciones independientes según su subcategoría, estado (por ejemplo: nuevo o usado) y fecha de vencimiento.  
* Todas las donaciones resultantes quedan registradas con estado "En depósito".

## ***Flujo 4: Proceso de matchmaking y asignación de destino***

**Actor(es) Protagonista(s):**

* Persona Administradora

**Precondiciones:**

* Donaciones disponibles en estado "En depósito".  
* Necesidades activas registradas por entidades beneficiarias.


**Acciones:**

1. Se ejecuta el proceso de vinculación (matchmaking) entre donaciones y necesidades (ya sea de forma automática por temporizador configurado o mediante disparo manual a demanda).  
2. La Persona Administradora visualiza el ranking generado por los algoritmos del sistema (por ejemplo: comparando los resultados de coincidencia semántica y prioridad a entidades sub-atendidas).  
3. La Persona Administradora selecciona y confirma manualmente a qué necesidad del ranking se asignará una donación determinada.

**Resultados esperados:**

* La donación seleccionada cambia su estado a "Asignación realizada".  
* Se notifica a la Entidad Beneficiaria sobre la asignación.  
* Se notifica a la Persona Donante informando que su aporte ya tiene un destino concreto.

## ***Flujo 5: Planificación logística y preparación de entregas***

**Actor(es) Protagonista(s):**

* Persona Administradora  
* Chofer

**Precondiciones:**

* Donaciones en estado "Asignación realizada".  
* Camiones dados de alta con sus capacidades físicas definidas (por ejemplo: volumen y carga máxima en kilos).

**Acciones:**

1. Se ejecuta la planificación de rutas para la flota de vehículos (disparada a demanda o por temporizador de prueba).  
2. El sistema se integra con el componente de optimización de rutas y genera el recorrido asignado a un camión determinado.  
3. Las donaciones incluidas en la ruta cambian a estado "Lista para entregar".  
4. El Chofer accede a su aplicación/panel y marca el inicio formal de su recorrido.

**Resultados esperados:**

* Las donaciones asociadas a la ruta cambian a estado "En traslado".  
* Se emite una notificación de inicio de viaje a las partes involucradas, incorporando el enlace al mapa interactivo de seguimiento. 


## ***Flujo 6: Monitoreo en tiempo real y confirmación de entrega***

**Actor(es) Protagonista(s):**

* Entidad Beneficiaria  
* Persona Donante

**Precondiciones:**

* Camión con ruta en curso y donaciones en estado "En traslado".

**Acciones:**

1. La Persona Donante y la Entidad Beneficiaria visualizan el mapa en vivo y observan cómo el vehículo actualiza su posición a lo largo del recorrido.  
2. El vehículo llega a la parada de destino.  
3. La Entidad Beneficiaria confirma la recepción de los bienes en la plataforma y sube una fotografía que atestigüe la entrega.  
4. Un usuario anónimo accede a la landing page pública y visualiza el caso de éxito reflejado en el mapa público con su fotografía asociada (sin haber iniciado sesión).

**Resultados esperados:**

* Movimiento del vehículo visible en pantalla en tiempo real.  
* La donación pasa al estado final "Entregada".  
* Envío de comprobante de entrega y agradecimiento a la Persona Donante.  
* Información visible públicamente en la landing page para brindar transparencia en el caso que aplique.

## ***Flujo 7: Verificación del grado de cobertura de una necesidad***

**Actor(es) Protagonista(s):**

* Entidad Beneficiaria

**Precondiciones:**

* Recepción confirmada de donaciones asignadas a una necesidad extraordinaria abierta (por ejemplo: 30 sillas) y a una necesidad recurrente (por ejemplo: 100 paquetes de fideos secos con periodicidad semanal).

**Acciones:**

1. La Entidad Beneficiaria consulta el estado de sus necesidades en su panel.  
2. Comprueba el impacto de la entrega recibida:  
   1. Si la cantidad recibida iguala o supera la solicitada, la necesidad se visualiza como "Satisfecha".  
   2. Si la entrega fue parcial (por ejemplo: se recibieron 6 sillas de las 30 solicitadas), el sistema muestra la cantidad restante y la necesidad permanece abierta.  
3. La Entidad Beneficiaria consulta la necesidad recurrente y verifica la demanda vigente para el período siguiente.

**Resultados esperados:**

* Se actualiza correctamente el balance de la necesidad según las donaciones recibidas.  
* Se comprueba que la necesidad extraordinaria satisfecha no vuelve a demandar bienes.  
* Sin intervención de la Entidad Beneficiaria, la necesidad recurrente presenta demanda vigente para el período siguiente por la cantidad objetivo. 

## ***Flujo 8: Panel de gamificación, difusión social y métricas de la Persona Donante***

**Actor(es) Protagonista(s):**

* Persona Donante  
* Persona Administradora


**Precondiciones:**

* Persona Donante con historial de donaciones efectivizadas en la plataforma.

**Acciones:**

1. La Persona Donante accede a su perfil y consulta su panel de impacto (por ejemplo: cantidad de organizaciones asistidas y gráfico histórico de donaciones).  
2. Ingresa al módulo de incentivos y consulta el avance de sus misiones (por ejemplo: la misión de realizar donaciones consecutivas).  
3. Al confirmarse el cumplimiento de una misión pendiente, el sistema le otorga una nueva insignia y actualiza su categoría de Persona Donante (por ejemplo: ascendiendo de categoría Colaborador a Sostenedor).  
4. El sistema genera la publicación automática del logro en una red social, mostrando el texto descriptivo y la imagen de la insignia obtenida.  
5. La Persona Administradora ingresa al módulo de estadísticas y visualiza el ranking mensual de Personas Donantes más activas (tras haberse ejecutado el cálculo programado o a demanda).

**Resultados esperados:**

* Actualización visual inmediata de progreso, insignias y categorías.  
* Evidencia de la publicación generada para la red social.  
* Ranking mensual generado de forma consistente.

# ***Parte II: Flujos Alternativos y Manejo de Errores***

## ***Flujo de Error 1: Control de accesos y seguridad***

**Actor(es) Protagonista(s):**

* Persona usuaria no autenticada/sin privilegios

**Precondiciones:**

* Servicios de backend y frontend operativos.

**Acciones:**

1. Un usuario no autenticado intenta ingresar de forma directa a una ruta protegida desde la barra de direcciones del navegador (por ejemplo: /admin/camiones).  
2. Se realiza una solicitud mediante una herramienta externa (por ejemplo: Postman) a un endpoint de creación de recursos sin proveer credenciales válidas o enviando credenciales expiradas.  
3. Un usuario con rol de Persona Donante intenta consumir un endpoint o vista exclusiva de Personas Administradoras (por ejemplo: la ejecución manual del matchmaking).

**Resultados esperados:**

* En el navegador: Redirección automática a la vista de login con mensaje de advertencia o renderizado de una página de acceso prohibido (403).  
* En peticiones sin autenticación: Respuesta con código HTTP 401 Unauthorized.  
* En peticiones con permisos insuficientes: Respuesta con código HTTP 403 Forbidden.  
* Ninguna operación no autorizada debe alterar el estado del sistema.

## ***Flujo de Error 2: Carga de datos inconsistentes y reglas de negocio***

**Actor(es) Protagonista(s):**

* Persona Administradora  
* Entidad Beneficiaria

**Precondiciones:**

* Usuario con permisos correspondientes autenticado en el sistema.

**Acciones:**

1. La Persona Administradora intenta registrar un bien perecedero cuya fecha de vencimiento es previa a la fecha actual.  
2. Una Entidad Beneficiaria intenta enviar una solicitud de necesidad con cantidad negativa o dejando campos obligatorios en blanco.

**Resultados esperados:**

* El sistema bloquea el registro e impide la persistencia de datos corruptos.  
* La interfaz de usuario señala claramente los campos con errores mediante mensajes descriptivos.  
* No se generan donaciones ni necesidades incompletas en la base de datos.

## ***Flujo de Error 3: Entrega no satisfactoria en destino logístico***

**Actor(es) Protagonista(s):**

* Chofer   
* Entidad Beneficiaria

**Precondiciones:**

* Camión en traslado con donación asignada.

**Acciones:**

1. El camión llega al destino pero la entrega no puede concretarse (por ejemplo: la sede de la entidad se encuentra cerrada o nadie responde).  
2. El Chofer registra en el sistema que la entrega no pudo realizarse, ingresando el motivo correspondiente (por ejemplo: "Se tocó timbre reiteradas veces y no hubo respuesta").

**Resultados esperados:**

* La donación pasa a estado "Entrega fallida".  
* El sistema notifica del incidente a la Entidad Beneficiaria, a la Persona Donante y a la Persona Administradora.  
* La donación queda señalada para regresar al depósito y poder ser replanificada a futuro.

# ***Parte III: Prueba de Resiliencia y Tolerancia a Fallos***

## ***Flujo de Resiliencia: Indisponibilidad de un servicio y funcionamiento degradado***

**Actor(es) Protagonista(s):**

* Persona Administradora  
* Persona Donante  
* Entidad Beneficiaria

**Precondiciones:**

*  Sistema en funcionamiento normal con sus módulos activos.

**Acciones:**

1. El equipo interrumpe de forma deliberada uno de los servicios del sistema (por ejemplo: apagando el servicio de notificaciones o el de incentivos).  
2. El usuario ejecuta una operación habitual en la plataforma (por ejemplo: registrar una nueva donación o confirmar la recepción de una entrega).  
3. Se observa la respuesta de la aplicación ante la ausencia del servicio dependiente.  
4. El equipo vuelve a poner en funcionamiento el servicio interrumpido.

**Resultados esperados:**

* **Operatividad principal garantizada**: La acción principal del usuario se completa correctamente sin interrupciones críticas ni pantallas de error no controladas (por ejemplo: sin errores 500).  
* **Degradación funcional**: El sistema continúa operando ofreciendo una experiencia coherente, informando al usuario si alguna funcionalidad accesoria no pudo completarse en el momento o postergando dicha tarea para más adelante.  
* **Recuperación**: Al restablecerse el servicio caído, el sistema reanuda las tareas pendientes y regulariza su estado sin pérdida de información ni necesidad de reiniciar toda la plataforma.

# ***Parte IV: Aspectos a Justificar por el Equipo en la Exposición***

## ***Estrategia de Autenticación y Autorización:***

Explicar cómo viaja la identidad del usuario entre el frontend y los diferentes servicios del sistema, y cómo se resuelven los permisos asociados a cada rol.

## ***Integraciones Asincrónicas (Mínimo dos casos):***

El equipo debe seleccionar y justificar dos casos donde se haya implementado una comunicación asincrónica.

## ***Mecanismo de Geolocalización y Actualización en Tiempo Real:***

Describir la arquitectura adoptada para que el camión transmita su posición geográfica y cómo esa información se refleja en la pantalla del usuario final sin necesidad de recargar la página.