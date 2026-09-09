package com.donatrack.servicionotificaciones.dto.notificaciones;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Setter
@Getter
public class NotificacionEntregaFallida {
    private Long entidadId;
    private Long donanteId;
    private LocalDateTime fechaEntrega;
    private String patenteCamion;
    private String motivo;
}
