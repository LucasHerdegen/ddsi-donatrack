package com.donatrack.servicionotificaciones.dto.notificaciones;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class NotificacionAsignacionRequest {

  @JsonAlias({"donanteId", "idDonante"})
  private Long idUsuario;

  @JsonAlias({"entidadNombre", "nombreEntidad"})
  private String entidad;

  private Long entidadBeneficiariaId;
  private Long entidadUsuarioId;
  private Long donacionId;
  private String descripcionDonacion;
}
