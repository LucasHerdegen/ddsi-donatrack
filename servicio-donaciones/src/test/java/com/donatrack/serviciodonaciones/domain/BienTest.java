package com.donatrack.serviciodonaciones.domain;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class BienTest
{
  private Bien bienQueVence(LocalDate fechaVencimiento)
  {
    return new Bien(null, "Leche", null, "litros", 10, null, fechaVencimiento != null, true, fechaVencimiento);
  }

  @Test
  @DisplayName("Un bien vencido ayer no está vigente")
  void esVigente_VencidoAyer_False()
  {
    assertThat(bienQueVence(LocalDate.now().minusDays(1)).esVigente()).isFalse();
  }

  @Test
  @DisplayName("Un bien que vence hoy sigue vigente")
  void esVigente_VenceHoy_True()
  {
    assertThat(bienQueVence(LocalDate.now()).esVigente()).isTrue();
  }

  @Test
  @DisplayName("Un bien que vence mañana está vigente")
  void esVigente_VenceManana_True()
  {
    assertThat(bienQueVence(LocalDate.now().plusDays(1)).esVigente()).isTrue();
  }

  @Test
  @DisplayName("Un bien sin fecha de vencimiento está vigente")
  void esVigente_SinFecha_True()
  {
    assertThat(bienQueVence(null).esVigente()).isTrue();
  }
}
