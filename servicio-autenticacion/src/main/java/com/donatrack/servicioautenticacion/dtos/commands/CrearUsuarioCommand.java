package com.donatrack.servicioautenticacion.dtos.commands;

public record CrearUsuarioCommand(String email, String username, String rol, String password)
{
}
