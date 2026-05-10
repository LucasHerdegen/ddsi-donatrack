package com.donatrack.servicionotificaciones.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class NotificacionAsignacionRequest {

    private String medio;
    private String tipo;
    private String entidad;

}

/*
Modelo de request
{
  "medio": "lucas@gmail.com",
  "tipo": "EMAIL",
  "entidad": "Comedor Esperanza"
}
*/

