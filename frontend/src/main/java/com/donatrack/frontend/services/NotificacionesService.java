package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.NotificacionDto;
import org.springframework.stereotype.Service;

import java.util.List;
import com.donatrack.frontend.mocks.DatosDeEjemplo;

@Service
public class NotificacionesService {

  public List<NotificacionDto> obtenerNotificaciones() {
    return DatosDeEjemplo.notificaciones();
  }
}
