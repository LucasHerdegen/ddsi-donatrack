package com.donatrack.serviciologistica.domain.entregas;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;

@Getter
@Setter
@NoArgsConstructor
@Entity("entregas_diarias")
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class EntregaDiaria
{
  @Id
  private ObjectId id;

  private LocalDate fechaEntrega;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  @Reference
  private Camion camion;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private List<Parada> paradas;

  @Setter(AccessLevel.NONE)
  private OffsetDateTime tiempoInicio;

  @Setter(AccessLevel.NONE)
  private OffsetDateTime tiempoFinal;

  private int duracion;
  private double distancia;

  public EntregaDiaria(
      LocalDate fechaEntrega,
      Camion camion,
      List<Parada> paradas,
      OffsetDateTime tiempoInicio,
      OffsetDateTime tiempoFinal,
      int duracion,
      double distancia) {
    this.fechaEntrega = fechaEntrega;
    this.camion = camion != null ? new Camion(camion.getId(), camion.getVolumen(), camion.getAltura(),
        camion.getCapacidadCarga(), camion.getPatente()) : null;
    this.paradas = paradas != null ? new ArrayList<>(paradas) : new ArrayList<>();
    this.tiempoInicio = tiempoInicio;
    this.tiempoFinal = tiempoFinal;
    this.duracion = duracion;
    this.distancia = distancia;
  }

  public EntregaDiaria(
      LocalDate fechaEntrega,
      Camion camion,
      List<Parada> paradas,
      OffsetDateTime tiempoInicio,
      OffsetDateTime tiempoFinal,
      int duracion,
      int distancia) {
    this(fechaEntrega, camion, paradas, tiempoInicio, tiempoFinal, duracion, (double) distancia);
  }

  public void setCamion(Camion camion)
  {
    this.camion = camion != null ? new Camion(camion.getId(), camion.getVolumen(), camion.getAltura(),
        camion.getCapacidadCarga(), camion.getPatente()) : null;
  }

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "Camion se clona en constructor/setter"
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

  public List<Parada> getParadas()
  {
    return this.paradas != null ? Collections.unmodifiableList(this.paradas) : Collections.emptyList();
  }

  /**
   * Indica si una parada corresponde a una entrega aún activa en la ruta.
   */
  public static boolean esParadaActiva(Parada parada) {
    if (parada == null || parada.isReplanificada() || parada.getEntrega() == null) {
      return false;
    }
    TipoEstado estado = parada.getEntrega().getTipoEstado();
    return estado == null
        || estado == TipoEstado.PENDIENTE
        || estado == TipoEstado.EN_TRASLADO;
  }

  public boolean tieneEntregasActivas() {
    return getParadas().stream().anyMatch(EntregaDiaria::esParadaActiva);
  }

  /**
   * Extrae los IDs de entregas que ya pertenecen a alguna entrega diaria no finalizada.
   */
  public static Set<Long> extraerEntregaIdsActivos(List<EntregaDiaria> rutasDiarias) {
    if (rutasDiarias == null || rutasDiarias.isEmpty()) {
      return Set.of();
    }
    Set<Long> activos = new HashSet<>();
    for (EntregaDiaria diaria : rutasDiarias) {
      if (diaria == null || !diaria.tieneEntregasActivas()) {
        continue;
      }
      for (Parada parada : diaria.getParadas()) {
        if (esParadaActiva(parada)) {
          Long entregaId = parada.getEntrega().getId();
          if (entregaId != null) {
            activos.add(entregaId);
          }
        }
      }
    }
    return Set.copyOf(activos);
  }
}
