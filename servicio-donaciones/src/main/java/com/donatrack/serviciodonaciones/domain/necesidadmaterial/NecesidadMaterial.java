package com.donatrack.serviciodonaciones.domain.necesidadmaterial;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "necesidad_material")
public class NecesidadMaterial
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(120)")
  private String nombre;

  @Column(name = "descripcion", columnDefinition = "TEXT")
  private String descripcion;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_subcategoria")
  private Subcategoria subcategoria;

  @Column(name = "cantidad_requerida")
  private int cantidadSolicitada;

  @Column(name = "cantidad_recibida")
  private int cantidadRecibida;

  @Column(name = "es_recurrente")
  private boolean esRecurrente;

  @Column(name = "fecha")
  private LocalDate fecha;

  @Column(name = "es_urgente")
  private boolean esUrgente;

  public boolean esSatisfecha(NecesidadMaterial necesidad, DonacionSegmentada donacion)
  {
    return cantidadSolicitada >= cantidadRecibida;
  }

  public void asignarDonacion(DonacionSegmentada donacionSegmentada)
  {
    if (donacionSegmentada != null)
    {
      this.cantidadRecibida += donacionSegmentada.cantidad();
    }
  }
}