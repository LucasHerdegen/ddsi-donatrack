package com.donatrack.servicionotificaciones.dto.notificaciones;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class NotificacionAsignacionRequest {
    private Long idUsuario;
    private String entidad;
    private  Long entidadBeneficiariaId;
    private  Long donacionId;
}


