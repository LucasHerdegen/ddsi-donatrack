package com.donatrack.scriptcamiones.simulacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.donatrack.scriptcamiones.cliente.ClienteRemotoException;
import com.donatrack.scriptcamiones.cliente.OsrmClient;
import com.donatrack.scriptcamiones.config.Configuracion;
import com.donatrack.scriptcamiones.dto.CoordenadaMensaje;
import com.donatrack.scriptcamiones.dto.ParadaRutaDto;
import com.donatrack.scriptcamiones.dto.PuntoDto;
import com.donatrack.scriptcamiones.dto.RutaDiariaDto;
import com.donatrack.scriptcamiones.modelo.CoordenadaGeo;
import com.donatrack.scriptcamiones.modelo.Trayecto;
import com.donatrack.scriptcamiones.publicador.CoordenadaPublisher;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;

class SimuladorFlotaTest {

  @Test
  void simulaMultiplesCamionesEnParaleloYOmiteElQueFallaEnOsrmSinDegradarALineaRecta()
      throws Exception {
    PuntoDto dep = new PuntoDto(-34.6000, -58.3800);
    RutaDiariaDto rutaOk1 = new RutaDiariaDto(
        "6520a0000000000000000001",
        "AB 123 CD",
        dep,
        List.of(new ParadaRutaDto(1, "Parada 1", -34.5990, -58.3800))
    );
    RutaDiariaDto rutaFallida = new RutaDiariaDto(
        "6520a0000000000000000002",
        "EF 456 GH",
        dep,
        List.of(new ParadaRutaDto(1, "Isla sin ruta", -34.1000, -58.0000))
    );
    RutaDiariaDto rutaOk2 = new RutaDiariaDto(
        "6520a0000000000000000003",
        "IJ 789 KL",
        dep,
        List.of(new ParadaRutaDto(1, "Parada 2", -34.5980, -58.3800))
    );
    RutaDiariaDto rutaSinParadas = new RutaDiariaDto(
        "6520a0000000000000000004",
        "MN 012 OP",
        dep,
        List.of()
    );

    CoordenadaGeo gDep = new CoordenadaGeo(-34.6000, -58.3800);
    CoordenadaGeo gP1 = new CoordenadaGeo(-34.5995, -58.3800);
    Trayecto trayectoCorto = new Trayecto(
        List.of(gDep, gP1, gDep),
        List.of(gDep.distanciaMetrosA(gP1))
    );

    OsrmClient osrmClient = mock(OsrmClient.class);
    when(osrmClient.obtenerTrayectoPorCalles(rutaOk1)).thenReturn(trayectoCorto);
    when(osrmClient.obtenerTrayectoPorCalles(rutaFallida))
        .thenThrow(new ClienteRemotoException("OSRM NoRoute"));
    when(osrmClient.obtenerTrayectoPorCalles(rutaOk2)).thenReturn(trayectoCorto);

    List<CoordenadaMensaje> publicados = new CopyOnWriteArrayList<>();
    CoordenadaPublisher publisher = new CoordenadaPublisher() {
      @Override
      public void publicar(CoordenadaMensaje mensaje) {
        publicados.add(mensaje);
      }

      @Override
      public void close() {
      }
    };

    Configuracion config = Configuracion.desde(
        Map.of(
            "intervalo.min.segundos", "0.005",
            "intervalo.max.segundos", "0.010",
            "velocidad.kmh", "100",
            "velocidad.multiplicador", "1000",
            "parada.espera.segundos", "0"
        )::get,
        k -> null
    );

    SimuladorFlota simulador = new SimuladorFlota(
        config,
        osrmClient,
        publisher,
        ms -> {},
        System::nanoTime,
        () -> 0.005
    );

    int simulados = simulador.ejecutar(List.of(rutaOk1, rutaFallida, rutaOk2, rutaSinParadas));

    assertThat(simulados).isEqualTo(2);
    assertThat(publicados)
        .extracting(CoordenadaMensaje::camionId)
        .contains("6520a0000000000000000001", "6520a0000000000000000003")
        .doesNotContain("6520a0000000000000000002", "6520a0000000000000000004");
  }

  @Test
  void conOsrmFallbackHabilitadoSimulaCamionConTrayectoInterpoladoCuandoFallaOsrm()
      throws Exception {
    PuntoDto dep = new PuntoDto(-34.6037, -58.3845);
    RutaDiariaDto rutaFallida = new RutaDiariaDto(
        "6520a0000000000000000002",
        "EF 456 GH",
        dep,
        List.of(new ParadaRutaDto(1, "Escobar", -34.5950, -58.3845))
    );

    OsrmClient osrmClient = mock(OsrmClient.class);
    when(osrmClient.obtenerTrayectoPorCalles(rutaFallida))
        .thenThrow(new ClienteRemotoException("OSRM timeout"));

    List<CoordenadaMensaje> publicados = new CopyOnWriteArrayList<>();
    CoordenadaPublisher publisher = new CoordenadaPublisher() {
      @Override
      public void publicar(CoordenadaMensaje mensaje) {
        publicados.add(mensaje);
      }

      @Override
      public void close() {
      }
    };

    Configuracion config = Configuracion.desde(
        Map.of(
            "intervalo.min.segundos", "0.005",
            "intervalo.max.segundos", "0.010",
            "velocidad.kmh", "100",
            "velocidad.multiplicador", "1000",
            "parada.espera.segundos", "0",
            "osrm.fallback", "true"
        )::get,
        k -> null
    );

    SimuladorFlota simulador = new SimuladorFlota(
        config,
        osrmClient,
        publisher,
        ms -> {},
        System::nanoTime,
        () -> 0.005
    );

    int simulados = simulador.ejecutar(List.of(rutaFallida));

    assertThat(simulados).isEqualTo(1);
    assertThat(publicados)
        .isNotEmpty()
        .extracting(CoordenadaMensaje::camionId)
        .containsOnly("6520a0000000000000000002");
  }

  @Test
  void consolidaMultiplesRutasDelMismoCamionEnUnaUnicaSimulacion() throws Exception {
    PuntoDto dep = new PuntoDto(-34.6037, -58.3845);
    RutaDiariaDto rutaA = new RutaDiariaDto(
        "6520a0000000000000000001",
        "AB 123 CD",
        dep,
        List.of(
            new ParadaRutaDto(1, "Escobar", -34.35115, -58.78980),
            new ParadaRutaDto(2, "Lujan", -34.57030, -59.10500)
        )
    );
    RutaDiariaDto rutaB = new RutaDiariaDto(
        "6520a0000000000000000001",
        "AB 123 CD",
        dep,
        List.of(
            new ParadaRutaDto(1, "Rinconcito", -34.57070, -58.53700),
            new ParadaRutaDto(2, "Escobar duplicada", -34.35115, -58.78980)
        )
    );

    List<RutaDiariaDto> consolidadas = SimuladorFlota.consolidarRutasPorCamion(
        List.of(rutaA, rutaB));

    assertThat(consolidadas).hasSize(1);
    RutaDiariaDto consolidada = consolidadas.get(0);
    assertThat(consolidada.camionId()).isEqualTo("6520a0000000000000000001");
    assertThat(consolidada.paradas())
        .extracting(p -> p.numero() + ":" + p.direccion())
        .containsExactly("1:Escobar", "2:Lujan", "3:Rinconcito");

    CoordenadaGeo gDep = new CoordenadaGeo(-34.6037, -58.3845);
    CoordenadaGeo gP1 = new CoordenadaGeo(-34.5990, -58.3845);
    Trayecto trayectoCorto = new Trayecto(
        List.of(gDep, gP1, gDep),
        List.of(gDep.distanciaMetrosA(gP1))
    );

    OsrmClient osrmClient = mock(OsrmClient.class);
    when(osrmClient.obtenerTrayectoPorCalles(consolidada)).thenReturn(trayectoCorto);

    List<CoordenadaMensaje> publicados = new CopyOnWriteArrayList<>();
    CoordenadaPublisher publisher = new CoordenadaPublisher() {
      @Override
      public void publicar(CoordenadaMensaje mensaje) {
        publicados.add(mensaje);
      }

      @Override
      public void close() {
      }
    };

    Configuracion config = Configuracion.desde(
        Map.of(
            "intervalo.min.segundos", "0.005",
            "intervalo.max.segundos", "0.010",
            "velocidad.kmh", "100",
            "velocidad.multiplicador", "1000",
            "parada.espera.segundos", "0"
        )::get,
        k -> null
    );

    SimuladorFlota simulador = new SimuladorFlota(
        config,
        osrmClient,
        publisher,
        ms -> {},
        System::nanoTime,
        () -> 0.005
    );

    int simulados = simulador.ejecutar(List.of(rutaA, rutaB));

    assertThat(simulados).isEqualTo(1);
    assertThat(publicados)
        .isNotEmpty()
        .extracting(CoordenadaMensaje::camionId)
        .containsOnly("6520a0000000000000000001");
  }
}

