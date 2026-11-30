package com.donatrack.servicionotificaciones.service.interfaces;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;

public interface IncentivosService {

    void notificarMisionCumplida(NotificacionMisionRequest event);
    void notificarCambioCategoria(NotificacionCategoriaRequest event);
    void notificarInsignia(NotificacionInsignia event);
}
