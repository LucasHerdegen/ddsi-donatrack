package com.donatrack.servicionotificaciones.service;

import com.donatrack.servicionotificaciones.domain.Notificacion;

public interface Notificador {

    void enviar (Notificacion notificacion);
}
