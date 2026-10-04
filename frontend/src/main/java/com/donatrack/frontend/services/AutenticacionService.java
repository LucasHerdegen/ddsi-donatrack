package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.SesionUsuario;

public interface AutenticacionService {
  SesionUsuario login(String username, String password);
  void registrar(String username, String email, String password, String rol);
}
