package com.donatrack.serviciologistica.domain.solicitudruta;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Entity
@Table(name = "solicitudes_ruta")
@Setter
@Getter
public class SolicitudRuta {

  @Id
  @Column(name = "request_id", nullable = false)
  private String requestId;
  @Column(name = "estado", nullable = false)
  private String estado; // PENDING, COMPLETED, FAILED
  @Column(name = "fecha_creacion")
  private LocalDateTime fechaCreacion;
}