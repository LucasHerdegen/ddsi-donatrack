package com.donatrack.frontend.config;

import com.donatrack.frontend.controllers.AuthController;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import jakarta.servlet.http.HttpSession;
import java.util.Locale;

public final class SeguridadUtil {

  private SeguridadUtil() {}

  public static boolean estaAutenticado(HttpSession session) {
    return obtenerSesion(session) != null;
  }

  public static boolean esAdmin(HttpSession session) {
    String rol = rolNormalizado(session);
    return "ADMIN".equals(rol) || "ADMINISTRADOR".equals(rol);
  }

  public static boolean esDonante(HttpSession session) {
    return "DONANTE".equals(rolNormalizado(session));
  }

  public static boolean esChofer(HttpSession session) {
    return "CHOFER".equals(rolNormalizado(session));
  }

  public static boolean esEntidadBeneficiaria(HttpSession session) {
    return "ENTIDAD_BENEFICIARIA".equals(rolNormalizado(session));
  }

  public static void marcarAdvertenciaLogin(HttpSession session, String mensaje) {
    if (session != null && mensaje != null && !mensaje.isBlank()) {
      session.setAttribute(AuthController.ATRIBUTO_ADVERTENCIA_LOGIN, mensaje);
    }
  }

  private static SesionUsuario obtenerSesion(HttpSession session) {
    if (session == null) {
      return null;
    }
    Object atributo = session.getAttribute(AuthController.ATRIBUTO_SESION);
    return atributo instanceof SesionUsuario sesion ? sesion : null;
  }

  private static String rolNormalizado(HttpSession session) {
    SesionUsuario sesion = obtenerSesion(session);
    if (sesion == null || sesion.rol() == null) {
      return "";
    }
    return sesion.rol().trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
  }
}
