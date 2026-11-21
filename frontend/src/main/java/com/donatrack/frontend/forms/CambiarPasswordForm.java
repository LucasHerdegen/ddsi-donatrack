package com.donatrack.frontend.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CambiarPasswordForm {

  @NotBlank(message = "Ingresá tu contraseña actual")
  private String passwordActual;

  @NotBlank(message = "Elegí una nueva contraseña")
  @Size(min = 8, max = 50, message = "Tiene que tener entre 8 y 50 caracteres")
  private String nuevaPassword;

  @NotBlank(message = "Repetí la nueva contraseña")
  private String confirmacionPassword;

  public boolean passwordsCoinciden() {
    return this.nuevaPassword != null && this.nuevaPassword.equals(this.confirmacionPassword);
  }

  public boolean nuevaEsDistintaALaActual() {
    return this.nuevaPassword != null && !this.nuevaPassword.equals(this.passwordActual);
  }
}
