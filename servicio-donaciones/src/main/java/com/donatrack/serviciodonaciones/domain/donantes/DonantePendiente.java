package com.donatrack.serviciodonaciones.domain.donantes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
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
    name = "donante_pendiente",
    indexes = {
        @Index(name = "idx_donante_pendiente_email", columnList = "email")
    })
public class DonantePendiente {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "nombre")
  private String nombre;

  @Column(name = "apellido")
  private String apellido;

  @Column(name = "documento")
  private Long documento;

  @Column(name = "genero")
  private String genero;

  @Column(name = "razon_social")
  private String razonSocial;

  @Column(name = "rubro")
  private String rubro;

  @Enumerated(value = EnumType.STRING)
  @Column(name = "tipo_donante")
  private TipoDonante tipoDonante;

  @Column(name = "email")
  private String email;

  @Column(name = "telefono")
  private String telefono;

  @Column(name = "password_generada")
  private String passwordGenerada;

  @Column(name = "origen_masivo")
  private Boolean origenMasivo;
}
