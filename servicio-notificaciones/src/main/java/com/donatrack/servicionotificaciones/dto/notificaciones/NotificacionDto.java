package com.donatrack.servicionotificaciones.dto.notificaciones;

import com.donatrack.servicionotificaciones.domain.Notificacion;

import java.time.LocalDateTime;

public record NotificacionDto(
    String medio,
    LocalDateTime fechaCreacion,
    String contenido,
    String tituloMensaje
) {
    public static NotificacionDto desde(Notificacion notificacion) {
        String medioStr = (notificacion.getMedioUtilizado() != null)
            ? notificacion.getMedioUtilizado().getMedio()
            : "EMAIL";
        return new NotificacionDto(
            medioStr,
            notificacion.getFechaCreacion(),
            notificacion.getMensaje(),
            notificacion.getTitulo()
        );
    }
}
