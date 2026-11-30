package com.donatrack.servicionotificaciones.dto.notificaciones;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Setter
@Getter
public class NotificacionEntregaRealizada {
    private Long entidadId;
    private Long donanteId;
    private Long entidadBeneficiariaId;
    private LocalDateTime fechaEntrega;
    private String patenteCamion;
}
