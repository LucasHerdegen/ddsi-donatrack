package com.donatrack.servicionotificaciones.dto.notificaciones;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class NotificacionInsignia {
  private Long idUsuario;
  private String nombreDonante;
  private String nombreInsignia;
  private String descripcion;
  private String fotoInsignia;
  private String urlPublicacion;
}
