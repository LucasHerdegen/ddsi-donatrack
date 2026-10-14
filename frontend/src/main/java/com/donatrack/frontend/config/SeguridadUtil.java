package com.donatrack.frontend.config;

import com.donatrack.frontend.controllers.AuthController;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import jakarta.servlet.http.HttpSession;

public final class SeguridadUtil {

  private SeguridadUtil() {}

  public static boolean esAdmin(HttpSession session) {
    if (session == null) {
      return false;
    }
    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
    if (sesion == null || sesion.rol() == null) {
      return false;
    }
    return "ADMIN".equalsIgnoreCase(sesion.rol()) || "ADMINISTRADOR".equalsIgnoreCase(sesion.rol());
  }

  public static boolean esDonante(HttpSession session) {
    if (session == null) {
      return false;
    }
    SesionUsuario sesion = (SesionUsuario) session.getAttribute(AuthController.ATRIBUTO_SESION);
    if (sesion == null || sesion.rol() == null) {
      return false;
    }
    return "DONANTE".equalsIgnoreCase(sesion.rol());
  }
}
