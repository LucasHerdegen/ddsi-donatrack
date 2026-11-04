package com.donatrack.frontend.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.donatrack.frontend.dto.vistas.MisionDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MisionDtoTest {

  @Test
  @DisplayName("El progreso y lo que falta se calculan en Java, no en la plantilla")
  void progresoParcial() {
    MisionDto mision = new MisionDto("Gran Aporte", "Dona más de 50", 20, 50, false);

    assertEquals(40, mision.porcentaje());
    assertEquals(30, mision.restante());
  }

  @Test
  @DisplayName("Una meta en 0 no divide por cero")
  void metaCero() {
    MisionDto mision = new MisionDto("Sin meta", "desc", 0, 0, true);

    assertEquals(100, mision.porcentaje());
    assertEquals(0, mision.restante());
  }

  @Test
  @DisplayName("Pasarse del objetivo no supera el 100% ni da un restante negativo")
  void progresoExcedido() {
    MisionDto mision = new MisionDto("Gran Aporte", "Dona más de 50", 70, 50, true);

    assertEquals(100, mision.porcentaje());
    assertEquals(0, mision.restante());
  }
}
