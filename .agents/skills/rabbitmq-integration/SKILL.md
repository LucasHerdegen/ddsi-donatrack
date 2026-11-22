---
name: rabbitmq-integration
description: >-
  Guides designing, implementing, and debugging asynchronous RabbitMQ producers, consumers,
  exchanges, queues, and routing keys across DonaTrack microservices. Use whenever adding or
  fixing event-driven flows between Autenticacion, Donaciones, Logistica, Incentivos,
  Notificaciones, or script-camiones.
---

# Integración Asincrónica con RabbitMQ (DonaTrack)

Previene errores frecuentes en arquitecturas distribuidas con RabbitMQ (colisiones de exchanges, deserialización JSON fallida o pérdida de mensajes ante servicios caídos).

## Reglas de Oro en DonaTrack

1. **Consultar siempre la topología oficial antes de tocar un `RabbitMQConfig`:**
   Ver [architecture-and-messaging.md](../../references/architecture-and-messaging.md#3-topología-completa-de-rabbitmq-5672--ui-15672).
   - `donaciones.topic` → **TopicExchange**
   - `auth.topic` → **TopicExchange**
   - `eventos` → **DirectExchange** (`durable=true`, `autoDelete=false`)
   - `coordenadas.exchange` → **DirectExchange**
2. **Nunca cambiar tipo o durabilidad de un exchange existente:** Si un servicio declara `eventos` como `TopicExchange` y otro como `DirectExchange`, RabbitMQ rechaza el canal con `406 PRECONDITION_FAILED`.
3. **Colas durables por consumidor:** Cada microservicio consumidor debe tener su propia cola durable (`QueueBuilder.durable(...)`) bindeada al exchange con la routing key acordada, evitando que dos servicios distintos "se roben" mensajes de la misma cola.
4. **Deserialización JSON desacoplada entre servicios:**
   - Usar `Jackson2JsonMessageConverter`.
   - En consumidores que reciben eventos publicados por otro microservicio (clases DTO en paquetes distintos), configurar `TypePrecedence.INFERRED` (como en `servicio-notificaciones`) o DTOs compatibles con `@JsonIgnoreProperties(ignoreUnknown = true)` para evitar `ClassNotFoundException` por header `__TypeId__`.
5. **Resiliencia ante broker o consumidor caído (Flujo de Resiliencia):**
   - Mantener `spring.rabbitmq.listener.simple.missing-queues-fatal=false` donde aplique.
   - Al publicar eventos desde una operación core (ej. registrar donación), encapsular errores transitorios de publicación o encolar de forma que no rompan la operación principal con un 500 inesperado; al recuperarse el consumidor, debe drenar los mensajes encolados.

## Pasos para Agregar o Depurar un Evento

1. **Definir contrato:** Nombre de exchange existente, routing key, payload JSON (solo IDs y datos mínimos, sin datos de contacto fuera de `servicio-notificaciones`) y cola(s) consumidora(s).
2. **Declarar beans coherentes** en productor y consumidor(es), parametrizando nombres en `application.properties`.
3. **Testear en aislamiento (JUnit 5 + Mockito):**
   - Productor: verificar llamada a `rabbitTemplate.convertAndSend(exchange, routingKey, payload)`.
   - Consumidor: testear el método `@RabbitListener` con JSON/DTO válido y con payload inválido (sin loops infinitos de requeue).
4. **Verificar en vivo (cuando Docker está arriba):**
   - Revisar exchanges, bindings y mensajes encolados en RabbitMQ Management (`http://localhost:15672`, credenciales dev `guest`/`guest`) o con:
     ```bash
     docker exec donatrack-rabbitmq rabbitmqctl list_queues name messages consumers
     docker exec donatrack-rabbitmq rabbitmqctl list_bindings
     ```
5. **Actualizar referencia:** Si se incorporó una nueva cola o routing key, actualizar `.agents/references/architecture-and-messaging.md`.
