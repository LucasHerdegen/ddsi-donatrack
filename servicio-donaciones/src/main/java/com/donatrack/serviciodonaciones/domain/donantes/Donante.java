package com.donatrack.serviciodonaciones.domain.donantes;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "donante")
public class Donante
{
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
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
