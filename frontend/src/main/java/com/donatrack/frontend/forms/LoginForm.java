package com.donatrack.frontend.forms;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginForm {

  @NotBlank(message = "Ingresá tu nombre de usuario")
  private String username;

  @NotBlank(message = "Ingresá tu contraseña")
  private String password;
}
