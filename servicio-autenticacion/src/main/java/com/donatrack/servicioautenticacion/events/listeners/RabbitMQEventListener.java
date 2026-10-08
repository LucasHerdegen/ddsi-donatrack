package com.donatrack.servicioautenticacion.events.listeners;

import com.donatrack.servicioautenticacion.config.RabbitMQConfig;
import com.donatrack.servicioautenticacion.dtos.commands.CrearUsuarioCommand;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;
import com.donatrack.servicioautenticacion.domain.Rol;
import com.donatrack.servicioautenticacion.services.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQEventListener
{

  private final AuthService authService;

  @RabbitListener(queues = RabbitMQConfig.QUEUE_CREAR_USUARIO)
  public void onCrearUsuario(CrearUsuarioCommand command)
  {
    log.info("Comando crear usuario recibido: {}", command);

    String generatedPassword = command.password() != null ? command.password() : UUID.randomUUID().toString().substring(0, 8);

    Rol rol = Rol.DONANTE;
    if (command.rol() != null)
    {
      try
      {
        rol = Rol.valueOf(command.rol().toUpperCase(java.util.Locale.ROOT));
      } catch (IllegalArgumentException e)
      {
        rol = Rol.DONANTE;
      }
    }

    UsuarioPostDto dto = new UsuarioPostDto(
        command.username() != null ? command.username() : command.email(),
        command.email(),
        generatedPassword,
        rol
    );

    try
    {
      authService.register(dto);

      log.info("Usuario creado exitosamente desde comando. Email enviado a {} con password temporal: {}",
          command.email(), generatedPassword);
    } catch (Exception e)
    {
      log.error("Error al procesar comando de creacion de usuario para {}: {}", command.email(), e.getMessage());
    }
  }
}
