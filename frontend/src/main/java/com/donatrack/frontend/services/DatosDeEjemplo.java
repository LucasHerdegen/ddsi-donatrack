package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.DonacionDestacadaDto;

import java.time.LocalDate;
import java.util.List;

public final class DatosDeEjemplo {

  private static final String FOTO_ALIMENTOS =
      "https://images.unsplash.com/photo-1551462147-ff29053bfc14?q=80&w=1470&auto=format&fit=crop";
  private static final String FOTO_MOBILIARIO =
      "https://images.unsplash.com/photo-1524758631624-e2822e304c36?q=80&w=1470&auto=format&fit=crop";
  private static final String FOTO_ABRIGO =
      "https://images.unsplash.com/photo-1544022613-e87ca75a784a?q=80&w=1470&auto=format&fit=crop";

  private DatosDeEjemplo() {
  }

  public static List<DonacionDestacadaDto> destacadas() {
    LocalDate hoy = LocalDate.now();

    return List.of(
        new DonacionDestacadaDto(
            "100 paquetes de fideos",
            "Comedor Escobar Sonrisas",
            FOTO_ALIMENTOS,
            hoy.minusDays(3)),
        new DonacionDestacadaDto(
            "Lote de mobiliario (mesas y sillas)",
            "Escuela Rural N° 12",
            FOTO_MOBILIARIO,
            hoy.minusDays(8)),
        new DonacionDestacadaDto(
            "50 camperas de abrigo",
            "Hospital Gandulfo",
            FOTO_ABRIGO,
            hoy.minusDays(15)),
        new DonacionDestacadaDto(
            "50 tetra-packs de puré de tomate",
            "La isla de Jeff",
            null,
            hoy.minusDays(21)),
        new DonacionDestacadaDto(
            "Material didáctico",
            "Hogar de Niños San Martín",
            null,
            hoy.minusDays(45))
    );
  }
}
