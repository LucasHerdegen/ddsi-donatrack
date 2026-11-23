package com.donatrack.scriptcamiones.simulacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.donatrack.scriptcamiones.dto.CoordenadaMensaje;
import com.donatrack.scriptcamiones.modelo.CoordenadaGeo;
import com.donatrack.scriptcamiones.modelo.Trayecto;
import com.donatrack.scriptcamiones.publicador.CoordenadaPublisher;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class CamionSimuladoTest {

  @Test
  void recorreParadasEnOrdenRespetaPausaVuelveAlDepositoYSigueLaPolilinea() {
    // Polilinea en L: deposito -> esquina -> parada1 -> parada2 -> esquina -> deposito
    CoordenadaGeo deposito = new CoordenadaGeo(-34.6000, -58.3800);
    CoordenadaGeo esquina = new CoordenadaGeo(-34.5950, -58.3800);
    CoordenadaGeo parada1 = new CoordenadaGeo(-34.5950, -58.3750);
    CoordenadaGeo parada2 = new CoordenadaGeo(-34.5900, -58.3750);

    List<CoordenadaGeo> vertices = List.of(
        deposito, esquina, parada1, parada2, parada1, esquina, deposito
    );
    double d1 = deposito.distanciaMetrosA(esquina) + esquina.distanciaMetrosA(parada1);
    double d2 = d1 + parada1.distanciaMetrosA(parada2);
    Trayecto trayecto = new Trayecto(vertices, List.of(d1, d2));

    List<CoordenadaMensaje> publicados = new ArrayList<>();
    CoordenadaPublisher publisher = new CoordenadaPublisher() {
      @Override
      public void publicar(CoordenadaMensaje mensaje) {
        publicados.add(mensaje);
      }

      @Override
      public void close() {
      }
    };

    AtomicLong relojNanos = new AtomicLong(0L);
    // 36 km/h = 10 m/s; multiplicador x10 => 100 m/s efectivos.
    // Espera simulada 120 s / 10 => 12 s reales de pausa en cada parada.
    CamionSimulado camion = new CamionSimulado(
        "6520a0000000000000000001",
        "AB 123 CD",
        trayecto,
        36.0,
        10.0,
        120.0,
        publisher,
        relojNanos::get,
        () -> 3.0
    );

    int iteraciones = 0;
    while (camion.ejecutarTick()) {
      relojNanos.addAndGet(3_000_000_000L);
      iteraciones++;
      assertThat(iteraciones).isLessThan(200);
    }

    assertThat(camion.haTerminado()).isTrue();
    assertThat(publicados).isNotEmpty();

    // Primer y ultimo punto deben ser el deposito
    CoordenadaMensaje primero = publicados.get(0);
    CoordenadaMensaje ultimo = publicados.get(publicados.size() - 1);
    assertThat(primero.latitud()).isCloseTo(deposito.latitud(), within(1e-7));
    assertThat(primero.longitud()).isCloseTo(deposito.longitud(), within(1e-7));
    assertThat(ultimo.latitud()).isCloseTo(deposito.latitud(), within(1e-7));
    assertThat(ultimo.longitud()).isCloseTo(deposito.longitud(), within(1e-7));

    // Con 12 s de pausa real y ticks cada 3 s, debe publicar al menos 4 veces en cada parada,
    // y visitar parada1 antes que parada2.
    List<Integer> indicesParada1 = indicesEnPunto(publicados, parada1);
    List<Integer> indicesParada2 = indicesEnPunto(publicados, parada2);
    assertThat(indicesParada1.size()).isGreaterThanOrEqualTo(4);
    assertThat(indicesParada2.size()).isGreaterThanOrEqualTo(4);
    assertThat(indicesParada1.get(0)).isLessThan(indicesParada2.get(0));

    // Invariante geometrica: toda coordenada publicada pertenece a algun segmento de la polilinea
    for (CoordenadaMensaje msg : publicados) {
      assertThat(perteneceAPolilinea(msg, vertices)).isTrue();
    }
  }

  @Test
  void enModoLoopReiniciaDesdeDepositoAlCompletarVuelta() {
    CoordenadaGeo deposito = new CoordenadaGeo(-34.6037, -58.3845);
    CoordenadaGeo parada = new CoordenadaGeo(-34.5950, -58.3845);
    List<CoordenadaGeo> vertices = List.of(deposito, parada, deposito);
    Trayecto trayecto = new Trayecto(vertices, List.of(deposito.distanciaMetrosA(parada)));

    List<CoordenadaMensaje> publicados = new ArrayList<>();
    CoordenadaPublisher publisher = new CoordenadaPublisher() {
      @Override
      public void publicar(CoordenadaMensaje mensaje) {
        publicados.add(mensaje);
      }

      @Override
      public void close() {
      }
    };

    AtomicLong relojNanos = new AtomicLong(0L);
    CamionSimulado camion = new CamionSimulado(
        "6520a0000000000000000001",
        "AB 123 CD",
        trayecto,
        100.0,
        50.0,
        0.0,
        publisher,
        relojNanos::get,
        () -> 1.0,
        true
    );

    for (int i = 0; i < 20; i++) {
      boolean sigue = camion.ejecutarTick();
      assertThat(sigue).isTrue();
      assertThat(camion.haTerminado()).isFalse();
      relojNanos.addAndGet(1_000_000_000L);
    }

    assertThat(publicados).hasSize(20);
    assertThat(indicesEnPunto(publicados, parada).size()).isGreaterThanOrEqualTo(2);
  }

  private static List<Integer> indicesEnPunto(
      List<CoordenadaMensaje> mensajes,
      CoordenadaGeo objetivo
  ) {
    List<Integer> indices = new ArrayList<>();
    for (int i = 0; i < mensajes.size(); i++) {
      CoordenadaMensaje m = mensajes.get(i);
      if (Math.abs(m.latitud() - objetivo.latitud()) < 1e-7
          && Math.abs(m.longitud() - objetivo.longitud()) < 1e-7) {
        indices.add(i);
      }
    }
    return indices;
  }

  private static boolean perteneceAPolilinea(
      CoordenadaMensaje punto,
      List<CoordenadaGeo> vertices
  ) {
    for (int i = 0; i < vertices.size() - 1; i++) {
      if (estaEnSegmento(punto.latitud(), punto.longitud(), vertices.get(i), vertices.get(i + 1))) {
        return true;
      }
    }
    return false;
  }

  private static boolean estaEnSegmento(
      double lat,
      double lon,
      CoordenadaGeo a,
      CoordenadaGeo b
  ) {
    double dx = b.longitud() - a.longitud();
    double dy = b.latitud() - a.latitud();
    double cruz = (lon - a.longitud()) * dy - (lat - a.latitud()) * dx;
    if (Math.abs(cruz) > 1e-9) {
      return false;
    }
    double minLat = Math.min(a.latitud(), b.latitud()) - 1e-9;
    double maxLat = Math.max(a.latitud(), b.latitud()) + 1e-9;
    double minLon = Math.min(a.longitud(), b.longitud()) - 1e-9;
    double maxLon = Math.max(a.longitud(), b.longitud()) + 1e-9;
    return lat >= minLat && lat <= maxLat && lon >= minLon && lon <= maxLon;
  }
}

