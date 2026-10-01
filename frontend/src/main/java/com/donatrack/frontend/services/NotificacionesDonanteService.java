package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.NotificacionDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificacionesDonanteService {

  public List<NotificacionDto> obtenerNotificaciones() {
    return DatosDeEjemplo.notificaciones();
  }
}
