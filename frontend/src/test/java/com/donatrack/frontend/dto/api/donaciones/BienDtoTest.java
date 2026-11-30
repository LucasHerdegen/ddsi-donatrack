package com.donatrack.frontend.dto.api.donaciones;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BienDtoTest {

  @Test
  @DisplayName("Happy Path (H-04): singulariza magnitudes estándar cuando la cantidad es 1")
  void cantidadFormateada_SingularizaCuandoCantidadEsUno() {
    assertThat(bienCon(1, "Unidades").cantidadFormateada()).isEqualTo("1 Unidad");
    assertThat(bienCon(1, "unidades").cantidadFormateada()).isEqualTo("1 unidad");
    assertThat(bienCon(1, "Paquetes").cantidadFormateada()).isEqualTo("1 Paquete");
    assertThat(bienCon(1, "Kilogramos (Kg)").cantidadFormateada()).isEqualTo("1 Kilogramo (Kg)");
    assertThat(bienCon(1, "Metros cúbicos (m³)").cantidadFormateada())
        .isEqualTo("1 Metro cúbico (m³)");
    assertThat(bienCon(1, null).cantidadFormateada()).isEqualTo("1 unidad");
  }

  @Test
  @DisplayName("Happy Path (H-04): conserva plural cuando cantidad > 1 o magnitud no estándar")
  void cantidadFormateada_ConservaPluralYCasosBorde() {
    assertThat(bienCon(6, "Unidades").cantidadFormateada()).isEqualTo("6 Unidades");
    assertThat(bienCon(100, "Paquetes").cantidadFormateada()).isEqualTo("100 Paquetes");
    assertThat(bienCon(1, "Palets").cantidadFormateada()).isEqualTo("1 Palets");
    assertThat(bienCon(5, null).cantidadFormateada()).isEqualTo("5 u.");
    assertThat(bienCon(null, "Unidades").cantidadFormateada()).isEmpty();
  }

  private BienDto bienCon(Integer cantidad, String magnitud) {
    return new BienDto("Bien prueba", null, null, cantidad, magnitud, false, true);
  }
}
