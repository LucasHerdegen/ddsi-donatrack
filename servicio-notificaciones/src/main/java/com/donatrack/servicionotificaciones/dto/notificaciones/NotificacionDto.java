package com.donatrack.servicionotificaciones.dto.notificaciones;

import com.donatrack.servicionotificaciones.domain.Notificacion;

import java.time.LocalDateTime;

public record NotificacionDto(
    Long id,
    String medio,
    LocalDateTime fechaCreacion,
    String contenido,
    String tituloMensaje,
    boolean leida
) {
    public NotificacionDto(
        String medio,
        LocalDateTime fechaCreacion,
        String contenido,
        String tituloMensaje
    ) {
        this(null, medio, fechaCreacion, contenido, tituloMensaje, false);
    }

    public static NotificacionDto desde(Notificacion notificacion) {
        String medioStr = (notificacion.getMedioUtilizado() != null)
            ? notificacion.getMedioUtilizado().getMedio()
            : "EMAIL";
        return new NotificacionDto(
            notificacion.getId(),
            medioStr,
            notificacion.getFechaCreacion(),
            notificacion.getMensaje(),
            notificacion.getTitulo(),
            notificacion.isLeida()
        );
    }
}
