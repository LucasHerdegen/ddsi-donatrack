package com.donatrack.servicionotificaciones.events;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class EventoInsigniaGanada {
    private String nombreDonante;
    private String nombreInsignia;
    private String descripcion;
    private Long idUsuario;
    private String fotoInsignia;
}
