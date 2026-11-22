package com.donatrack.frontend.dto.vistas;

import com.donatrack.frontend.config.FlexibleLocalDateTimeDeserializer;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.time.LocalDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RankingNecesidadesDto(
    Long id,
    String tipoAlgoritmo,
    String nombreAlgoritmo,
    String descripcionAlgoritmo,
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    LocalDateTime fechaCalculo,
    DonacionSegmentadaDto donacion,
    List<NecesidadMaterialDto> necesidades) {

  public RankingNecesidadesDto {
    necesidades = necesidades == null ? List.of() : List.copyOf(necesidades);
  }

  public RankingNecesidadesDto(
      Long id,
      DonacionSegmentadaDto donacion,
      List<NecesidadMaterialDto> necesidades) {
    this(id, null, null, null, null, donacion, necesidades);
  }

  public RankingNecesidadesDto(Long id, List<NecesidadMaterialDto> necesidades) {
    this(id, null, null, null, null, null, necesidades);
  }

  public RankingNecesidadesDto(List<NecesidadMaterialDto> necesidades) {
    this(null, null, null, null, null, null, necesidades);
  }

  @Override
  public String nombreAlgoritmo() {
    if (nombreAlgoritmo != null && !nombreAlgoritmo.isBlank()) {
      return nombreAlgoritmo;
    }
    return id != null ? ("Ranking #" + id) : "Ranking";
  }

  @Override
  public List<NecesidadMaterialDto> necesidades() {
    return List.copyOf(necesidades);
  }
}
