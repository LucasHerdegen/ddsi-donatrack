package com.donatrack.serviciodonaciones.dtos.asignacionDonaciones;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsignacionRankingRequestDto {

  @NotNull(message = "El ID de la donación es obligatorio")
  private Long donacionId;

  @NotNull(message = "El ID de la necesidad material es obligatorio")
  private Long necesidadMaterialId;
}
