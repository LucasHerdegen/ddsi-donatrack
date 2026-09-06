package com.donatrack.servicionotificaciones.dto.notificaciones;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class NotificacionEntregaEnTraslado {
    private Long usuarioId;
    private LocalDateTime fechaEntrega;
    private String patenteCamion;
}
