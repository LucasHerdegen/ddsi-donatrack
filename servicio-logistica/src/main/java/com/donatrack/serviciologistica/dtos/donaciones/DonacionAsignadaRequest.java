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
    Long donanteId,
    List<BienDto> bienes,
    String destino,
    double latitud,
    double longitud,
    double pesoKg,
    double volumenM3,
    @JsonAlias("entidadBeneficiriaId")
    Long entidadBeneficiariaId,
    Long entidadUsuarioId) {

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
        null);
  }
}
