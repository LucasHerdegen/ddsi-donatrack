package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.SesionUsuario;

public interface AutenticacionService {
  /**
   * El identificador es el nombre de usuario o el correo: cuál de los dos es,
   * lo resuelve el servicio de autenticación, que es el único que tiene los
   * usuarios. El frontend solo transporta lo que la persona escribió.
   */
  SesionUsuario login(String identificador, String password);

  SesionUsuario registrar(String username, String email, String password, String rol);

  SesionUsuario socialLogin(String token, String provider);

  SesionUsuario cambiarPassword(String passwordActual, String nuevaPassword);
}
