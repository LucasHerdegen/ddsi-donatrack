package com.donatrack.serviciodonaciones.domain.donantes;

public interface Donante
{
  Long getId();

  void setId(Long id);

  void notificar();
}
