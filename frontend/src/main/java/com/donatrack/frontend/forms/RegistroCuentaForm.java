package com.donatrack.frontend.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegistroCuentaForm {

  @NotBlank(message = "Elegí un nombre de usuario")
  @Size(min = 3, max = 50, message = "Tiene que tener entre 3 y 50 caracteres")
  private String username;

  @NotBlank(message = "Ingresá tu correo electrónico")
  @Pattern(regexp = "[^\\s@]+@[^\\s@]+\\.[A-Za-z]{2,}",
      message = "Ingresá un correo electrónico válido, por ejemplo jperez@ejemplo.com")
  private String email;

  @NotBlank(message = "Elegí una contraseña")
  @Size(min = 8, message = "Tiene que tener al menos 8 caracteres")
  private String password;

  @NotBlank(message = "Repetí la contraseña")
  private String confirmacionPassword;

  @NotNull(message = "Elegí qué tipo de cuenta querés crear")
  private TipoCuenta tipoCuenta;

  public boolean passwordsCoinciden() {
    return this.password != null && this.password.equals(this.confirmacionPassword);
  }
}
