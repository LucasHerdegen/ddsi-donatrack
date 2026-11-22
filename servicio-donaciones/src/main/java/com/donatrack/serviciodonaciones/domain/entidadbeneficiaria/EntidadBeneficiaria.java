package com.donatrack.serviciodonaciones.domain.entidadbeneficiaria;

import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "entidad_beneficiaria")
public class EntidadBeneficiaria {

  @Id
  private Long id;

  @Column(name = "id_usuario", unique = true)
  private Long usuarioId;

  @Column(name = "razon_social", columnDefinition = "VARCHAR(50)")
  private String razonSocial;

  @Embedded
  private Ubicacion ubicacion;

  @Setter(AccessLevel.NONE)
  @Getter(AccessLevel.NONE)
  @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @JoinColumn(name = "id_entidad_beneficiaria")
  private List<NecesidadMaterial> necesidades;

  public EntidadBeneficiaria(String razonSocial, Ubicacion ubicacion) {
    this.razonSocial = razonSocial;
    this.ubicacion = ubicacion;
  }

  public List<NecesidadMaterial> getNecesidades() {
    return necesidades != null ? Collections.unmodifiableList(necesidades) : null;
  }

  public void setNecesidades(List<NecesidadMaterial> necesidades) {
    this.necesidades = necesidades != null ? new ArrayList<>(necesidades) : null;
  }

  public Long getUsuarioIdEfectivo() {
    return this.usuarioId != null ? this.usuarioId : this.id;
  }

  public void agregarNecesidad(NecesidadMaterial necesidad) {
    if (this.necesidades == null) {
      this.necesidades = new ArrayList<>();
    }
    this.necesidades.add(necesidad);
  }
}
