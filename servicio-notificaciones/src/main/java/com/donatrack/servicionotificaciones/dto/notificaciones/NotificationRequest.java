package com.donatrack.servicionotificaciones.dto.notificaciones;

public record NotificationRequest(Long idUsuario, TipoUser tipo, String mensaje){
}
