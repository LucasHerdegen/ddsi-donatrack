package com.donatrack.scriptcamiones.modelo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

class TrayectoTest {

  @Test
  void interpolaSobreTramosDeCalleEnFormaDeLSinCortarEdificios() {
    // Esquina en forma de L: primero sube hacia el norte (misma longitud -58.3816),
    // luego dobla al este (misma latitud -34.5937). Nunca debe pasar por el interior!
    CoordenadaGeo origen = new CoordenadaGeo(-34.6037, -58.3816);
    CoordenadaGeo esquina = new CoordenadaGeo(-34.5937, -58.3816);
    CoordenadaGeo destino = new CoordenadaGeo(-34.5937, -58.3716);

    double tramo1 = origen.distanciaMetrosA(esquina);
    double tramo2 = esquina.distanciaMetrosA(destino);

    Trayecto trayecto = new Trayecto(
        List.of(origen, esquina, destino),
        List.of(tramo1)
    );

    assertThat(trayecto.distanciaTotalMetros()).isCloseTo(tramo1 + tramo2, within(0.01));
    assertThat(trayecto.posicionEn(-50.0)).isEqualTo(origen);
    assertThat(trayecto.posicionEn(0.0)).isEqualTo(origen);
    assertThat(trayecto.posicionEn(trayecto.distanciaTotalMetros() + 200.0)).isEqualTo(destino);

    // A mitad del primer tramo debe seguir exactamente sobre longitud -58.3816
    CoordenadaGeo mitadTramo1 = trayecto.posicionEn(tramo1 / 2.0);
    assertThat(mitadTramo1.longitud()).isCloseTo(-58.3816, within(1e-9));
    assertThat(mitadTramo1.latitud()).isCloseTo(-34.5987, within(1e-4));

    // En la esquina exacta
    CoordenadaGeo enEsquina = trayecto.posicionEn(tramo1);
    assertThat(enEsquina.latitud()).isCloseTo(esquina.latitud(), within(1e-9));
    assertThat(enEsquina.longitud()).isCloseTo(esquina.longitud(), within(1e-9));

    // A mitad del segundo tramo debe seguir exactamente sobre latitud -34.5937
    CoordenadaGeo mitadTramo2 = trayecto.posicionEn(tramo1 + tramo2 / 2.0);
    assertThat(mitadTramo2.latitud()).isCloseTo(-34.5937, within(1e-9));
    assertThat(mitadTramo2.longitud()).isCloseTo(-58.3766, within(1e-4));
  }

  @Test
  void validaArgumentosDelTrayectoYCoordenadas() {
    CoordenadaGeo p1 = new CoordenadaGeo(-34.60, -58.38);
    assertThatThrownBy(() -> new Trayecto(List.of(p1), List.of()))
        .isInstanceOf(IllegalArgumentException.class);

    CoordenadaGeo p2 = new CoordenadaGeo(-34.59, -58.38);
    assertThatThrownBy(() -> new Trayecto(List.of(p1, p2), List.of(999_999.0)))
        .isInstanceOf(IllegalArgumentException.class);

    assertThatThrownBy(() -> new CoordenadaGeo(-95.0, -58.0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}

