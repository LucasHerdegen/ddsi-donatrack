package com.donatrack.serviciologistica.domain.entregas;

import com.donatrack.serviciologistica.domain.entregas.estados.Estado;
import com.donatrack.serviciologistica.domain.entregas.estados.Estados;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.bienes.BienDto;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Property;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity("entregas")
@edu.umd.cs.findbugs.annotations.SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class Entrega
{
  @Id
  private Long id;

  private LocalDate fechaEntregada;
  private Estado estado;
  private String destino;
  private double latitud;
  private double longitud;
  private Long entidadBeneficiariaId;
  private Long donanteId;
  private double pesoKg;
  private double volumenM3;
  private String codigo; // diferente a id ya que el servicio externo necesita una identificacion de tipo string (cualquier cosa me lo preguntan)

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private List<Bien> bienes;

  @Getter(AccessLevel.NONE)
  @Setter(AccessLevel.NONE)
  private List<String> fotos;

  public Entrega(Long id, Long donanteId, List<Bien> bienes, String destino, double latitud, double longitud, double pesoKg, double volumenM3, Long entidadBeneficiriaId)
  {
    this.id = id;
    this.donanteId = donanteId;
    this.bienes = bienes;
    this.destino = destino;
    this.latitud = latitud;
    this.longitud = longitud;
    this.pesoKg = pesoKg;
    this.volumenM3 = volumenM3;
    this.entidadBeneficiariaId = entidadBeneficiriaId;
  }

  public Entrega(List<Bien> bienes, String destino, Long entidadBeneficiariaId, Long donanteId)
  {
    this.bienes = bienes != null ? new ArrayList<>(bienes) : new ArrayList<>();
    this.destino = destino;
    this.entidadBeneficiariaId = entidadBeneficiariaId;
    this.fotos = new ArrayList<>();
    this.donanteId = donanteId;

    this.fechaEntregada = null;
    this.estado = Estados.getEstado(TipoEstado.PENDIENTE);
  }

  public void pasarSiguienteEstado(TipoEstado tipoEstado)
  {
    this.estado.pasarSiguienteEstado(this, tipoEstado);
  }

  public List<Bien> getBienes()
  {
    return Collections.unmodifiableList(this.bienes);
  }

  public void agregarFotos(List<String> fotos)
  {
    this.fotos.addAll(fotos);
  }

  public TipoEstado getTipoEstado()
  {
    return this.estado.getTipoEstado();
  }

}
