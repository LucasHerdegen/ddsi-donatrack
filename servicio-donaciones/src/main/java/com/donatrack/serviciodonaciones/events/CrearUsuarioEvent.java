package com.donatrack.serviciodonaciones.events;

public record CrearUsuarioEvent(String email, String username, String rol, String password)
{
}
