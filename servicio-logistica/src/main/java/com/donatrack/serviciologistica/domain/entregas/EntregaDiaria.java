package com.donatrack.serviciologistica.domain.entregas;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import java.time.OffsetDateTime;
import java.util.Date;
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
  private List<Parada> paradas;

  @Setter(AccessLevel.NONE)
  private OffsetDateTime tiempoInicio;

  @Setter(AccessLevel.NONE)
  private OffsetDateTime tiempoFinal;

  private int duracion;
  private int distancia;
  private Long id;



  public EntregaDiaria(LocalDate fechaEntrega, Camion camion, List<Parada> paradas, OffsetDateTime tiempoInicio, OffsetDateTime tiempoFinal, int duracion, int distancia)
  {
    this.fechaEntrega = fechaEntrega;
    this.camion = camion != null ? new Camion(camion.getId(), camion.getVolumen(), camion.getAltura(),
        camion.getCapacidadCarga(), camion.getPatente()) : null;
    this.paradas = paradas != null ? new ArrayList<>(paradas) : new ArrayList<>();
    this.tiempoInicio = tiempoInicio;
    this.tiempoFinal = tiempoFinal;
    this.duracion = duracion;
    this.distancia = distancia;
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

  public void iniciarRuta() {
    this.paradas.forEach(parada -> parada.getEntrega().pasarSiguienteEstado(TipoEstado.EN_TRASLADO));
  }

  public List<Entrega> getEntregas()
  {
    return this.paradas != null ? Collections.unmodifiableList(this.paradas.stream().map(Parada::getEntrega).toList()) : Collections.emptyList();
  }
}
