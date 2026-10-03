package com.donatrack.servicioautenticacion.listeners;

import com.donatrack.servicioautenticacion.domain.RegistroSesion;
import com.donatrack.servicioautenticacion.repositories.RegistroSesionRepository;
import com.donatrack.servicioautenticacion.repositories.UsuariosRepository;
import com.donatrack.servicioautenticacion.utils.RequestUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Component
public class LoginFallidoListener
{
  private final UsuariosRepository usuariosRepository;
  private final RegistroSesionRepository registroSesionRepository;
  private final RequestUtils requestUtils;

  @Value("${app.max-tries}")
  private Integer maxTries;

  @EventListener
  public void onLoginFallido(AuthenticationFailureBadCredentialsEvent event)
  {
    var username = (String) event.getAuthentication().getPrincipal();

    var usuario = this.usuariosRepository.findByUsername(username)
        .orElse(this.usuariosRepository.findByEmail(username).orElse(null)
        );

    if (usuario == null)
      return;

    var request = this.requestUtils.obtenerRequestActual();

    var userAgent = request.getHeader("User-Agent");
    var ip = this.requestUtils.extraerIp(request);

    var registroSesion = new RegistroSesion(ip, userAgent, false, usuario);

    this.registroSesionRepository.save(registroSesion);

    Integer intentosFallidos = usuario.getIntentosFallidos() + 1;
    usuario.setIntentosFallidos(intentosFallidos);

    if (intentosFallidos >= this.maxTries)
    {
      usuario.setCuentaBloqueada(true);
      usuario.setFechaDesbloqueo(LocalDateTime.now().plusMinutes(15));
    }

    this.usuariosRepository.save(usuario);
  }
}
