package com.donatrack.frontend.clients;

import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import org.springframework.stereotype.Component;

@Component
public class AutenticacionApiClient {


  public SesionUsuario login(String identificador, String password) {
    throw new BackendNoDisponibleException(
        "La integracion con servicio-autenticacion todavia no esta implementada");
  }

  public void registrar(String username, String email, String password, String rol) {
    throw new BackendNoDisponibleException(
        "La integracion con servicio-autenticacion todavia no esta implementada");
  }
}
