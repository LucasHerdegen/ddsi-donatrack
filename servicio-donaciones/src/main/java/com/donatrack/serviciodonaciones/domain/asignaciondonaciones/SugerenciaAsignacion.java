package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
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
  private EntidadBeneficiaria entidadSugerida;
  private int posicionRanking;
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

  public void setEntidadSugerida(EntidadBeneficiaria entidad) {
    this.entidadSugerida = entidad != null ? new EntidadBeneficiaria(
        entidad.getRazonSocial(),
        entidad.getDireccion(),
        entidad.getContacto()
    ) : null;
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

  public EntidadBeneficiaria getEntidadSugerida() {
    return this.entidadSugerida != null ? new EntidadBeneficiaria(
        this.entidadSugerida.getRazonSocial(),
        this.entidadSugerida.getDireccion(),
        this.entidadSugerida.getContacto()
    ) : null;
  }

  public SugerenciaAsignacion(
      DonacionSegmentada donacion,
      EntidadBeneficiaria entidadSugerida,
      int posicionRanking,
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

    this.entidadSugerida = entidadSugerida != null ? new EntidadBeneficiaria(
        entidadSugerida.getRazonSocial(),
        entidadSugerida.getDireccion(),
        entidadSugerida.getContacto()
    ) : null;

    this.posicionRanking = posicionRanking;
    this.fechaGeneracion = fechaGeneracion;
    this.estado = estado;
  }
}
