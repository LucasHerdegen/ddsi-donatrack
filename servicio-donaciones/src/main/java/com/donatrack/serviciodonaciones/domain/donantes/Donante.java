package com.donatrack.serviciodonaciones.domain.donantes;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(
    name = "donante",
    indexes = {
        @Index(name = "idx_donante_documento", columnList = "documento")
    })
public class Donante {
  @Id
  private Long id;

  @Column(name = "nombre", columnDefinition = "VARCHAR(50)")
  private String nombre;

  @Column(name = "apellido", columnDefinition = "VARCHAR(50)")
  private String apellido;

  @Column(name = "fecha_nacimiento")
  private LocalDate fechaNacimiento;

  @Column(name = "documento")
  private Long documento;

  @Column(name = "genero", columnDefinition = "VARCHAR(50)")
  private String genero;

  @Embedded
  private Ubicacion ubicacion;

  @Column(name = "razon_social", columnDefinition = "VARCHAR(50)")
  private String razonSocial;

  @Column(name = "rubro", columnDefinition = "VARCHAR(50)")
  private String rubro;

  @Enumerated(value = EnumType.STRING)
  @Column(name = "tipo")
  private TipoDonante tipoDonante;
}
