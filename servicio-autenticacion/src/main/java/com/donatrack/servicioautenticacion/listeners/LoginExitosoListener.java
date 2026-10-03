package com.donatrack.servicioautenticacion.listeners;

import com.donatrack.servicioautenticacion.domain.RegistroSesion;
import com.donatrack.servicioautenticacion.repositories.RegistroSesionRepository;
import com.donatrack.servicioautenticacion.repositories.UsuariosRepository;
import com.donatrack.servicioautenticacion.utils.RequestUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoginExitosoListener
{
  private final UsuariosRepository usuariosRepository;
  private final RegistroSesionRepository registroSesionRepository;
  private final RequestUtils requestUtils;

  @EventListener
  public void onLoginExitoso(AuthenticationSuccessEvent event)
  {
    var username = event.getAuthentication().getName();

    var request = this.requestUtils.obtenerRequestActual();

    var userAgent = request.getHeader("User-Agent");
    var ip = this.requestUtils.extraerIp(request);

    var usuario = this.usuariosRepository.findByUsername(username)
        .orElseGet(() -> this.usuariosRepository.findByEmail(username).orElseThrow(
            () -> new IllegalStateException("Ha ocurrido un error al momento de recuperar al usuario...")
            )
        );

    usuario.setIntentosFallidos(0);
    usuario.setCuentaBloqueada(false);
    usuario.setFechaDesbloqueo(null);

    this.usuariosRepository.save(usuario);

    var registroSesion = new RegistroSesion(ip, userAgent, true, usuario);

    this.registroSesionRepository.save(registroSesion);
  }
}
