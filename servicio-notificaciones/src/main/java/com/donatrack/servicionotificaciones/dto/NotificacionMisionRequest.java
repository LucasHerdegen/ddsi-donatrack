package com.donatrack.servicionotificaciones.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class NotificacionMisionRequest {

    private String medio;
    private String tipo;
    private String mision;

}
