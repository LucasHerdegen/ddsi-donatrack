package com.donatrack.serviciodonaciones.events;

import java.util.List;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class DonacionAsignadaEvent {

  private final Long donacionId;
  private final Long donanteId;
  private final Long entidadBeneficiariaId;
  private final Long entidadUsuarioId;
  private final String entidadNombre;
  private final String descripcionDonacion;
  private final String destino;
  private final double latitud;
  private final double longitud;
  private final double pesoKg;
  private final double volumenM3;
  private final String codigo;
  private final List<BienAsignadoPayload> bienes;

  public DonacionAsignadaEvent(
      Long donacionId,
      Long donanteId,
      Long entidadBeneficiariaId) {
    this(
        donacionId,
        donanteId,
        entidadBeneficiariaId,
        null,
        null,
        null,
        null,
        0.0,
        0.0,
        0.0,
        0.0,
        null,
        List.of());
  }

  public DonacionAsignadaEvent(
      Long donacionId,
      Long donanteId,
      Long entidadBeneficiariaId,
      Long entidadUsuarioId,
      String entidadNombre,
      String descripcionDonacion,
      String destino,
      double latitud,
      double longitud,
      double pesoKg,
      double volumenM3,
      List<BienAsignadoPayload> bienes) {
    this(
        donacionId,
        donanteId,
        entidadBeneficiariaId,
        entidadUsuarioId,
        entidadNombre,
        descripcionDonacion,
        destino,
        latitud,
        longitud,
        pesoKg,
        volumenM3,
        null,
        bienes);
  }

  public DonacionAsignadaEvent(
      Long donacionId,
      Long donanteId,
      Long entidadBeneficiariaId,
      Long entidadUsuarioId,
      String entidadNombre,
      String descripcionDonacion,
      String destino,
      double latitud,
      double longitud,
      double pesoKg,
      double volumenM3,
      String codigo,
      List<BienAsignadoPayload> bienes) {
    this.donacionId = donacionId;
    this.donanteId = donanteId;
    this.entidadBeneficiariaId = entidadBeneficiariaId;
    this.entidadUsuarioId = entidadUsuarioId;
    this.entidadNombre = entidadNombre;
    this.descripcionDonacion = descripcionDonacion;
    this.destino = destino;
    this.latitud = latitud;
    this.longitud = longitud;
    this.pesoKg = pesoKg;
    this.volumenM3 = volumenM3;
    this.codigo = codigo != null && !codigo.isBlank()
        ? codigo
        : ("ENT-" + (donacionId != null ? String.format("%03d", donacionId) : "000"));
    this.bienes = bienes == null ? List.of() : List.copyOf(bienes);
  }

  public Long getIdUsuario() {
    return this.donanteId;
  }

  public String getEntidad() {
    return this.entidadNombre;
  }
}
