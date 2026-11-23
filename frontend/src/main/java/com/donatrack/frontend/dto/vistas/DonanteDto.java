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
