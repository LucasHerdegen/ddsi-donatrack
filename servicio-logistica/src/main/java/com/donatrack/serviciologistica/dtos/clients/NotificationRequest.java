package com.donatrack.serviciologistica.dtos.clients;

public record NotificationRequest(Long idUsuario, TipoUser tipo, String mensaje)
{
}
