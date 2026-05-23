package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Setter
@Getter
public class SugerenciaAsignacion {
  private Long id;
  @Setter(AccessLevel.NONE)
  @Getter(AccessLevel.NONE)
  private DonacionSegmentada donacion;
  @Setter(AccessLevel.NONE)
  @Getter(AccessLevel.NONE)
  private List<EntidadBeneficiaria> entidadesSugeridas;
  private LocalDateTime fechaGeneracion;
  private EstadoSugerencia estado;

  // tengo que hacer esto a mano o sino mvn me llora DIOS

  public void setDonacion(DonacionSegmentada donacion) {
    this.donacion = donacion != null ? new DonacionSegmentada(
        donacion.getFechaIngreso(),
        donacion.getDonante(),
        donacion.getDescripcion(),
        donacion.getBienes(),
        donacion.getSubcategoria()
        ) : null;
  }

  public void setEntidadesSugeridas(List<EntidadBeneficiaria> entidades) {
    this.entidadesSugeridas = entidades != null ? new ArrayList<>(entidades) : null;
  }

  public DonacionSegmentada getDonacion() {
    return this.donacion != null ? new DonacionSegmentada(
        this.donacion.getFechaIngreso(),
        this.donacion.getDonante(),
        this.donacion.getDescripcion(),
        this.donacion.getBienes(),
        this.donacion.getSubcategoria()
    ) : null;
  }

  public List<EntidadBeneficiaria> getEntidadesSugeridas() {
    return Collections.unmodifiableList(entidadesSugeridas);
  }

  public SugerenciaAsignacion(
      DonacionSegmentada donacion,
      LocalDateTime fechaGeneracion,
      EstadoSugerencia estado
  ) {

    this.donacion = donacion != null ? new DonacionSegmentada(
        donacion.getFechaIngreso(),
        donacion.getDonante(),
        donacion.getDescripcion(),
        donacion.getBienes(),
        donacion.getSubcategoria()
    ) : null;

    this.entidadesSugeridas = new ArrayList<>();
    this.fechaGeneracion = fechaGeneracion;
    this.estado = estado;
  }
}
