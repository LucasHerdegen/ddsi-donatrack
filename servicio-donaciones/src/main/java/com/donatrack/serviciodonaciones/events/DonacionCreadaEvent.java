package com.donatrack.serviciodonaciones.events;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@RequiredArgsConstructor
@Getter
public class DonacionCreadaEvent
{
  private final Long donacionId;
  private final Long donanteId;
  private final String categoriaBienes;
  private final int cantidadItems;
  private final LocalDate fecha;
}
