package com.donatrack.servicioautenticacion.events.listeners;

import com.donatrack.servicioautenticacion.config.RabbitMQConfig;
import com.donatrack.servicioautenticacion.domain.Rol;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;
import com.donatrack.servicioautenticacion.dtos.commands.CrearUsuarioCommand;
import com.donatrack.servicioautenticacion.services.AuthService;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQEventListener {

  private final AuthService authService;

  @RabbitListener(
      queues = RabbitMQConfig.QUEUE_CREAR_USUARIO,
      concurrency = "${donatrack.rabbitmq.crear-usuario.concurrency:6-10}")
  public void onCrearUsuario(CrearUsuarioCommand command) {
    log.debug("Comando crear usuario recibido para email={}", command.email());

    String generatedPassword = command.password() != null
        ? command.password()
        : UUID.randomUUID().toString().substring(0, 8);

    Rol rol = Rol.DONANTE;
    if (command.rol() != null) {
      try {
        rol = Rol.valueOf(command.rol().toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException e) {
        rol = Rol.DONANTE;
      }
    }

    UsuarioPostDto dto = new UsuarioPostDto(
        command.username() != null ? command.username() : command.email(),
        command.email(),
        generatedPassword,
        rol);

    try {
      authService.registrarDesdeImportacion(dto);
      log.debug("Usuario procesado desde comando de importación para email={}", command.email());
    } catch (Exception e) {
      log.error(
          "Error al procesar comando de creación de usuario para {}: {}",
          command.email(),
          e.getMessage());
    }
  }
}
