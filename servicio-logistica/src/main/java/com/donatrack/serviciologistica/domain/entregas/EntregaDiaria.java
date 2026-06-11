package com.donatrack.serviciologistica.domain.entregas;

import com.donatrack.serviciologistica.domain.transportes.Camion;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class EntregaDiaria
{
  private LocalDate fechaEntrega;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private Camion camion;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private List<Entrega> entregas;

  private Ruta ruta;

  private Long id;

  public EntregaDiaria(LocalDate fechaEntrega, Camion camion, List<Entrega> entregas, Ruta ruta)
  {
    this.fechaEntrega = fechaEntrega;
    this.camion = camion != null ? new Camion(camion.getId(), camion.getVolumen(), camion.getAltura(),
        camion.getCapacidadCarga(), camion.getPatente()) : null;
    this.entregas = entregas != null ? new ArrayList<>(entregas) : new ArrayList<>();
    this.ruta = ruta;
  }

  public void setCamion(Camion camion)
  {
    this.camion = camion != null ? new Camion(camion.getId(), camion.getVolumen(), camion.getAltura(),
        camion.getCapacidadCarga(), camion.getPatente()) : null;
  }

  @edu.umd.cs.findbugs.annotations.SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "No pasa nada si expongo el camion, que hincha bolas"
  )
  public Camion getCamion()
  {
    return this.camion;
  }

  public void setEntregas(List<Entrega> entregas)
  {
    this.entregas = entregas != null ? new ArrayList<>(entregas) : new ArrayList<>();
  }

  public List<Entrega> getEntregas()
  {
    return this.entregas != null ? Collections.unmodifiableList(this.entregas) : Collections.emptyList();
  }
}
