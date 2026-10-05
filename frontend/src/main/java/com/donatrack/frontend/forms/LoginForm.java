package com.donatrack.frontend.forms;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginForm {

  /**
   * Acepta el nombre de usuario o el correo, indistintamente. Por eso no
   * lleva validación de formato: no se sabe cuál de los dos es, y decidirlo
   * acá seria adivinar algo que solo el servicio de autenticación sabe.
   */
  @NotBlank(message = "Ingresá tu usuario o correo electrónico")
  private String identificador;

  @NotBlank(message = "Ingresá tu contraseña")
  private String password;
}
