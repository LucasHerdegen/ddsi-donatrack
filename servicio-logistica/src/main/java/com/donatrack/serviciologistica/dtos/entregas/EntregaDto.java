package com.donatrack.serviciologistica.dtos.entregas;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.bienes.BienDto;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(force = true)
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class EntregaDto {
  private final Long id;
  private final LocalDate fechaEntregada;
  private final TipoEstado estado;
  private final String destino;
  private final Long entidadBeneficiariaId;
  private final String motivoFalla;

  @Getter(AccessLevel.NONE)
  private final List<BienDto> bienes;

  @Builder
  public EntregaDto(
      Long id,
      LocalDate fechaEntregada,
      TipoEstado estado,
      String destino,
      Long entidadBeneficiariaId,
      String motivoFalla,
      List<BienDto> bienes) {
    this.id = id;
    this.fechaEntregada = fechaEntregada;
    this.estado = estado;
    this.destino = destino;
    this.entidadBeneficiariaId = entidadBeneficiariaId;
    this.motivoFalla = motivoFalla;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : new ArrayList<>();
  }

  public List<BienDto> getBienes() {
    return this.bienes == null ? Collections.emptyList() : Collections.unmodifiableList(this.bienes);
  }

  public static class EntregaDtoBuilder {
    public EntregaDtoBuilder bienes(List<BienDto> bienes) {
      this.bienes = bienes != null ? new ArrayList<>(bienes) : new ArrayList<>();
      return this;
    }
  }
}
