package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.clients.AutenticacionApiClient;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.AutenticacionService;
import com.donatrack.frontend.mocks.UsuariosDeEjemplo;
import org.springframework.stereotype.Service;

@Service
public class AutenticacionServiceImplem implements AutenticacionService {

  private final AutenticacionApiClient apiClient;

  public AutenticacionServiceImplem(AutenticacionApiClient apiClient) {
    this.apiClient = apiClient;
  }

  public SesionUsuario login(String identificador, String password) {
    try {
      return this.apiClient.login(identificador, password);
    } catch (BackendNoDisponibleException e) {
      return UsuariosDeEjemplo.login(identificador, password);
    }
  }

  public void registrar(String username, String email, String password, String rol) {
    try {
      this.apiClient.registrar(username, email, password, rol);
    } catch (BackendNoDisponibleException e) {
      UsuariosDeEjemplo.registrar(username, email);
    }
  }
}
