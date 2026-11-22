package com.donatrack.serviciodonaciones.dtos.asignacionDonaciones;

import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class RankingNecesidadesDto {

  private Long id;
  private String tipoAlgoritmo;
  private String nombreAlgoritmo;
  private String descripcionAlgoritmo;
  private LocalDateTime fechaCalculo;
  private DonacionSegmentadaDto donacion;
  private List<NecesidadMaterialDto> necesidades;

  public List<NecesidadMaterialDto> getNecesidades() {
    return necesidades != null ? Collections.unmodifiableList(necesidades) : Collections.emptyList();
  }
}
