package com.donatrack.servicionotificaciones.dto.notificaciones;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class NotificacionCategoriaRequest {
    private Long idUsuario;
    private String categoria;
}
