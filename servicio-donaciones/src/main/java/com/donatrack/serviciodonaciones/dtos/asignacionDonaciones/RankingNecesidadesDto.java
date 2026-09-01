package com.donatrack.serviciodonaciones.dtos.asignacionDonaciones;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import lombok.Builder;
import lombok.Getter;
import java.util.List;

@Builder
@Getter
public class RankingNecesidadesDto {
  private Long id;
  private DonacionSegmentadaDto donacion;
  private List<NecesidadMaterialDto> necesidades;
}
