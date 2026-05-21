package com.donatrack.servicionotificaciones.Events;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class EventoInsigniaGanada {
    private String nombreDonante;
    private String nombreInsignia;
    private String descripcion;
}
