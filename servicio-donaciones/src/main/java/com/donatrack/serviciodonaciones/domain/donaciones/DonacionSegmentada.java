package com.donatrack.serviciodonaciones.domain.donaciones;

import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Representa una donación en el sistema de donaciones.
 * Una donación está compuesta por una fecha de ingreso, un donante que la realiza,
 * una descripción opcional, una lista de bienes donados, y una subcategoría que
 * agrupa a los bienes en una clasificación específica.
 */
@NoArgsConstructor
@Entity
@Table(name = "donacion_segmentada")
@Getter
public class DonacionSegmentada
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Setter
  private Long id;

  @Column(name = "fecha_ingreso")
  private LocalDate fechaIngreso;

  @Enumerated(value = EnumType.STRING)
  @Column(name = "estado")
  private TipoEstadoDonacion tipoEstado;

  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
  @JoinColumn(name = "id_donacion_segmentada")
  @Getter(AccessLevel.NONE)
  private List<Bien> bienes;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_subcategoria")
  private Subcategoria subcategoria;

  @ManyToOne(fetch = FetchType.LAZY)
  @Setter
  @JoinColumn(name = "id_entidad_beneficiaria")
  private EntidadBeneficiaria entidadBeneficiaria;

  @ManyToOne(fetch = FetchType.LAZY)
  @Setter
  @JoinColumn(name = "id_necesidad_material")
  private NecesidadMaterial necesidadMaterial;

  @Column(name = "justificacion", columnDefinition = "TEXT")
  @Setter
  private String justificacion;

  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
  @JoinColumn(name = "id_donacion_segmentada")
  @Getter(AccessLevel.NONE)
  private List<RegistroEstado> historialEstados = new ArrayList<>();

  @ElementCollection
  @CollectionTable(name = "donacion_segmentada_fotos", joinColumns = @JoinColumn(name = "id_donacion_segmentada"))
  @Column(name = "foto_url")
  @Getter(AccessLevel.NONE)
  private List<String> fotos = new ArrayList<>();

  public List<RegistroEstado> getHistorialEstados()
  {
    return Collections.unmodifiableList(historialEstados);
  }

  public List<String> getFotos()
  {
    return Collections.unmodifiableList(fotos);
  }

  public void agregarFotos(List<String> nuevasFotos)
  {
    if (nuevasFotos != null)
    {
      this.fotos.addAll(nuevasFotos);
    }
  }

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP",
      justification = "Si."
  )
  public EntidadBeneficiaria getEntidadBeneficiaria()
  {
    return entidadBeneficiaria;
  }

  // TODO CHEQUEAR
  public DonacionSegmentada(LocalDate fechaIngreso, List<Bien> bienes, Subcategoria subcategoria)
  {
    this.fechaIngreso = fechaIngreso;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.subcategoria = subcategoria;
    this.justificacion = null;
    this.tipoEstado = TipoEstadoDonacion.EN_DEPOSITO;
    this.entidadBeneficiaria = null;
    this.historialEstados.add(new RegistroEstado(null, this.tipoEstado, LocalDateTime.now()));
  }

  public DonacionSegmentada(LocalDate fechaIngreso, List<Bien> bienes, Subcategoria subcategoria, Long id)
  {
    this.fechaIngreso = fechaIngreso;
    this.bienes = bienes != null ? new ArrayList<>(bienes) : null;
    this.subcategoria = subcategoria;
    this.justificacion = null;
    this.tipoEstado = TipoEstadoDonacion.EN_DEPOSITO;
    this.id = id;
    this.entidadBeneficiaria = null;
    this.historialEstados.add(new RegistroEstado(null, this.tipoEstado, LocalDateTime.now()));
  }

  public List<Bien> getBienes()
  {
    return bienes != null ? Collections.unmodifiableList(bienes) : null;
  }

  public int cantidad()
  {
    return bienes != null ? bienes.stream().mapToInt(Bien::getCantidad).sum() : 0;
  }

//  public void asignar(EntidadBeneficiaria entidadBeneficiaria)
//  {
//    this.estado.asignar(this, entidadBeneficiaria);
//  }
//
//  public void marcarVencida()
//  {
//    this.estado.marcarVencida(this);
//  }
//
//  public void preparar()
//  {
//    this.estado.preparar(this);
//  }
//
//  public void despachar()
//  {
//    this.estado.despachar(this);
//  }
//
//  public void entregar()
//  {
//    this.estado.entregar(this);
//  }
//
//  public void registrarFalla(String justificacion)
//  {
//    this.estado.registrarFalla(this, justificacion);
//  }

  public void setTipoEstado(TipoEstadoDonacion tipoEstado)
  {
    this.tipoEstado = tipoEstado;
    this.historialEstados.add(new RegistroEstado(null, this.tipoEstado, LocalDateTime.now()));
  }
}

