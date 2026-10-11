package com.donatrack.serviciodonaciones.domain.entidadbeneficiaria;

import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "entidad_beneficiaria")
public class EntidadBeneficiaria
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "razon_social", columnDefinition = "VARCHAR(50)")
  private String razonSocial;

  @Embedded
  private Ubicacion ubicacion;

  @Setter(AccessLevel.NONE)
  @Getter(AccessLevel.NONE)
  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "id_entidad_beneficiaria")
  private List<NecesidadMaterial> necesidades;

  public List<NecesidadMaterial> getNecesidades()
  {
    return necesidades != null ? Collections.unmodifiableList(necesidades) : null;
  }

  public void setNecesidades(List<NecesidadMaterial> necesidades)
  {
    this.necesidades = necesidades != null ? new ArrayList<>(necesidades) : null;
  }

  public void agregarNecesidad(NecesidadMaterial necesidad)
  {
    if (this.necesidades == null)
    {
      this.necesidades = new ArrayList<>();
    }
    this.necesidades.add(necesidad);
  }

  public EntidadBeneficiaria(String razonSocial, Ubicacion ubicacion)
  {
    this.razonSocial = razonSocial;
    this.ubicacion = ubicacion;
  }
}