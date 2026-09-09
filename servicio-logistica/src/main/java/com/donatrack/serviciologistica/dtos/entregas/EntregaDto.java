package com.donatrack.serviciologistica.dtos.entregas;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.bienes.BienDto;
import lombok.*;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@NoArgsConstructor(force = true)
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class EntregaDto
{
  private final ObjectId id;
  private final LocalDate fechaEntregada;
  private final TipoEstado estado;
  private final String destino;
  private final Long entidadBeneficiariaId;

  @Getter(AccessLevel.NONE)
  private final List<BienDto> bienes;

  @Builder
  public EntregaDto(ObjectId id, LocalDate fechaEntregada, TipoEstado estado, String destino, Long entidadBeneficiariaId, List<BienDto> bienes)
  {
    this.id = id;
    this.fechaEntregada = fechaEntregada;
    this.estado = estado;
    this.destino = destino;
    this.entidadBeneficiariaId = entidadBeneficiariaId;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : new ArrayList<>();
  }

  public List<BienDto> getBienes()
  {
    return this.bienes == null ? Collections.emptyList() : Collections.unmodifiableList(this.bienes);
  }

  public static class EntregaDtoBuilder
  {
    public EntregaDtoBuilder bienes(List<BienDto> bienes)
    {
      this.bienes = bienes != null ? new ArrayList<>(bienes) : new ArrayList<>();
      return this;
    }
  }
}
