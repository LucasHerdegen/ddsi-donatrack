package com.donatrack.frontend.dto.vistas;

import com.donatrack.frontend.config.FlexibleLocalDateTimeDeserializer;
import com.donatrack.frontend.dto.api.donaciones.UbicacionDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.time.LocalDateTime;
import java.util.Locale;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonanteDto(
    Long id,
    String nombre,
    String apellido,
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    LocalDateTime fechaNacimiento,
    Long documento,
    String genero,
    UbicacionDto ubicacion,
    String razonSocial,
    String rubro,
    TipoDonante tipoDonante
) {

  public boolean esPersona() {
    return tipoDonante == TipoDonante.PERSONA;
  }

  public boolean tieneTipo() {
    return tipoDonante != null;
  }

  public String etiquetaTipo() {
    return tipoDonante != null ? tipoDonante.getEtiqueta() : "Sin tipo asignado";
  }

  public Long documentoValido() {
    return (documento != null && documento > 0L) ? documento : null;
  }

  public String nombreContacto() {
    String nom = nombre != null ? nombre.trim() : "";
    String ape = apellido != null ? apellido.trim() : "";
    String completo = (nom + " " + ape).trim();
    return completo.isBlank() ? null : completo;
  }

  public String nombreParaSaludo() {
    if (esPersona()) {
      return nombreContacto();
    }
    if (razonSocial != null && !razonSocial.isBlank()) {
      return razonSocial.trim();
    }
    return nombreContacto();
  }

  public String nombreMostrable() {
    String saludo = nombreParaSaludo();
    if (saludo != null) {
      return saludo;
    }
    return tipoDonante != null ? "Perfil pendiente" : "Perfil sin completar";
  }

  public String generoLegible() {
    if (genero == null || genero.isBlank()) {
      return "No informado";
    }
    String normalizado = genero.trim().toUpperCase(Locale.ROOT);
    return switch (normalizado) {
      case "MASCULINO" -> "Masculino";
      case "FEMENINO" -> "Femenino";
      case "OTRO" -> "Otro";
      case "PREFIERO_NO_DECIRLO" -> "Prefiero no decirlo";
      default -> {
        String legible = genero.trim().replace('_', ' ').toLowerCase(Locale.ROOT);
        yield Character.toUpperCase(legible.charAt(0)) + legible.substring(1);
      }
    };
  }
}
