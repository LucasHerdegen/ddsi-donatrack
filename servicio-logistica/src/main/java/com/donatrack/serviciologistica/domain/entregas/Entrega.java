package com.donatrack.serviciologistica.domain.entregas;

import com.donatrack.serviciologistica.domain.entregas.estados.Estado;
import com.donatrack.serviciologistica.domain.entregas.estados.Estados;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity("entregas")
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class Entrega {

  @Id
  private Long id;

  private LocalDate fechaEntregada;
  private Estado estado;
  private String destino;
  private double latitud;
  private double longitud;
  private Long entidadBeneficiariaId;
  private Long entidadUsuarioId;
  private Long donanteId;
  private double pesoKg;
  private double volumenM3;
  private String codigo;
  private String motivoFalla;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private List<Bien> bienes;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private List<String> fotos;

  public Entrega(
      Long id,
      Long donanteId,
      List<Bien> bienes,
      String destino,
      double latitud,
      double longitud,
      double pesoKg,
      double volumenM3,
      Long entidadBeneficiariaId) {
    this.id = id;
    this.donanteId = donanteId;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : new ArrayList<>();
    this.destino = destino;
    this.latitud = latitud;
    this.longitud = longitud;
    this.pesoKg = pesoKg;
    this.volumenM3 = volumenM3;
    this.entidadBeneficiariaId = entidadBeneficiariaId;
    this.fotos = new ArrayList<>();
    this.estado = Estados.getEstado(TipoEstado.PENDIENTE);
  }

  public Entrega(
      List<Bien> bienes,
      String destino,
      Long entidadBeneficiariaId,
      Long donanteId) {
    this.bienes = bienes != null ? new ArrayList<>(bienes) : new ArrayList<>();
    this.destino = destino;
    this.entidadBeneficiariaId = entidadBeneficiariaId;
    this.fotos = new ArrayList<>();
    this.donanteId = donanteId;

    this.fechaEntregada = null;
    this.estado = Estados.getEstado(TipoEstado.PENDIENTE);
  }

  public void pasarSiguienteEstado(TipoEstado tipoEstado) {
    this.estado.pasarSiguienteEstado(this, tipoEstado);
  }

  public List<Bien> getBienes() {
    return this.bienes != null ? Collections.unmodifiableList(this.bienes) : Collections.emptyList();
  }

  public List<String> getFotos() {
    return this.fotos != null ? Collections.unmodifiableList(this.fotos) : Collections.emptyList();
  }

  public void reemplazarBienes(List<Bien> nuevosBienes) {
    this.bienes = nuevosBienes != null ? new ArrayList<>(nuevosBienes) : new ArrayList<>();
  }

  public void agregarFotos(List<String> nuevasFotos) {
    if (this.fotos == null) {
      this.fotos = new ArrayList<>();
    }
    if (nuevasFotos != null) {
      this.fotos.addAll(nuevasFotos);
    }
  }

  public TipoEstado getTipoEstado() {
    return this.estado != null ? this.estado.getTipoEstado() : TipoEstado.PENDIENTE;
  }

  public Long getEntidadUsuarioIdEfectivo() {
    return this.entidadUsuarioId != null
        ? this.entidadUsuarioId
        : this.entidadBeneficiariaId;
  }
}
