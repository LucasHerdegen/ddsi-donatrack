package com.donatrack.serviciologistica.dtos.donaciones;

import com.donatrack.serviciologistica.dtos.bienes.BienDto;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;

@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionAsignadaRequest(
    Long donacionId,
    @JsonAlias({"idUsuario", "idDonante"})
    Long donanteId,
    List<BienDto> bienes,
    String destino,
    double latitud,
    double longitud,
    double pesoKg,
    double volumenM3,
    @JsonAlias({"entidadBeneficiriaId", "entidadId"})
    Long entidadBeneficiariaId,
    Long entidadUsuarioId,
    @JsonAlias({"deliveryCode", "codigoEntrega"})
    String codigo,
    @JsonAlias({"descripcion", "detalle"})
    String descripcionDonacion,
    @JsonAlias({"entidad", "nombreEntidad"})
    String entidadNombre) {

  public DonacionAsignadaRequest {
    bienes = bienes == null ? List.of() : List.copyOf(bienes);
  }

  public DonacionAsignadaRequest(
      Long donacionId,
      Long donanteId,
      List<BienDto> bienes,
      String destino,
      double latitud,
      double longitud,
      double pesoKg,
      double volumenM3,
      Long entidadBeneficiariaId,
      Long entidadUsuarioId) {
    this(
        donacionId,
        donanteId,
        bienes,
        destino,
        latitud,
        longitud,
        pesoKg,
        volumenM3,
        entidadBeneficiariaId,
        entidadUsuarioId,
        null,
        null,
        null);
  }

  public DonacionAsignadaRequest(
      Long donacionId,
      Long donanteId,
      List<BienDto> bienes,
      String destino,
      double latitud,
      double longitud,
      double pesoKg,
      double volumenM3,
      Long entidadBeneficiariaId) {
    this(
        donacionId,
        donanteId,
        bienes,
        destino,
        latitud,
        longitud,
        pesoKg,
        volumenM3,
        entidadBeneficiariaId,
        null,
        null,
        null,
        null);
  }
}
