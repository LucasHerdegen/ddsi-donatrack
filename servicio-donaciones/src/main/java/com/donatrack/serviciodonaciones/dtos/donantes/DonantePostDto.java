package com.donatrack.serviciodonaciones.dtos.donantes;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record DonantePostDto(@NotNull TipoDonante tipoDonante, @NotNull String razonSocial, @NotNull String rubro,
                             @NotNull String nombre, @NotNull String apellido, @NotNull Long documento,
                             @NotNull String genero, @NotNull UbicacionDto ubicacion,
                             @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime fechaNacimiento)
{
}
