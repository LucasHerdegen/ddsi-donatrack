package com.donatrack.serviciodonaciones.dtos;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class StatePayload
{
  private final boolean positive;
  private final String data;
}
