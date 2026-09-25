package com.donatrack.servicioautenticacion.dtos;

public record AuthDto(String token, String tokenType, Long expiresIn)
{
}
