package com.donatrack.servicionotificaciones.dto.notificaciones;

import java.time.LocalDateTime;

import com.donatrack.servicionotificaciones.domain.Notificacion;
import lombok.Data;

public record NotificacionDto(
    String medio,
    LocalDateTime fechaCreacion,
    String contenido,
    String tituloMensaje
) {
    public static NotificacionDto desde(Notificacion notificacion) {
        return new NotificacionDto(
            notificacion.getMedioUtilizado().getMedio(),
            notificacion.getFechaCreacion(),
            notificacion.getMensaje(),
            notificacion.getTitulo()
        );
    }
}
