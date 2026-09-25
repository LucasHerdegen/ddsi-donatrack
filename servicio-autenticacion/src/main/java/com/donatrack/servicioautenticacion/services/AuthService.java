package com.donatrack.servicioautenticacion.services;

import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;

public interface AuthService
{
  AuthDto register(UsuarioPostDto usuarioPostDto);
}
