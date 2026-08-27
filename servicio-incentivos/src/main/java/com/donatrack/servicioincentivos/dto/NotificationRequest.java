package com.donatrack.servicioincentivos.dto;

public record NotificationRequest(Long idUsuario, TipoUser tipo, String mensaje){
}
