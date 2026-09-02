package com.donatrack.serviciodonaciones.domain.importadorcsv;

import lombok.Getter;

@Getter
public class DonanteInput
{
  private String tipoPersona;
  private String tipoDocumento;
  private String documento;
  private String nombre;
  private String email;
  private String telefono;

  public DonanteInput(String tipoPersona, String tipoDocumento, String documento,
                      String nombre, String email, String telefono)
  {
    this.tipoPersona = tipoPersona;
    this.tipoDocumento = tipoDocumento;
    this.documento = documento;
    this.nombre = nombre;
    this.email = email;
    this.telefono = telefono;
  }

}
