package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.services.NotificacionesService;
import org.springframework.stereotype.Service;

import java.util.List;
import com.donatrack.frontend.mocks.DatosDeEjemplo;

@Service
public class NotificacionesServiceImplem implements NotificacionesService {

  @Override
  public List<NotificacionDto> obtenerNotificaciones() {
    return DatosDeEjemplo.notificaciones();
  }
}
