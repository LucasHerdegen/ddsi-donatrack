package com.donatrack.serviciodonaciones.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.AlgoritmoAsignacion;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.AsignadorDonaciones;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.CompatibilidadSemantica;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.PrioridadSubatendidos;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.RankingNecesidades;
import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.TipoAlgoritmoAsignacion;
import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AlgoritmosMatchmakingTest {

  @Test
  @DisplayName("CompatibilidadSemantica prioriza texto/volumen/extraordinaria y excluye cerradas")
  void compatibilidadSemanticaOrdenaPorScoreYExcluyeCerradas() {
    Subcategoria sillas = new Subcategoria("Sillas y Bancos", null, 30L);
    Bien bien = new Bien(
        1L, "Sillas escolares madera tapizadas", null, "unidades", 10, sillas, false, true, null);
    DonacionSegmentada donacion =
        new DonacionSegmentada(LocalDate.now(), List.of(bien), sillas, 2L);

    EntidadBeneficiaria e1 = new EntidadBeneficiaria("Escobar", new Ubicacion());
    e1.setId(1L);
    NecesidadMaterial nMatch = crearNecesidad(101L, sillas,
        "Sillas escolares de madera", 10, 0, false);
    e1.agregarNecesidad(nMatch);

    EntidadBeneficiaria e2 = new EntidadBeneficiaria("Quilmes", new Ubicacion());
    e2.setId(2L);
    NecesidadMaterial nParcial = crearNecesidad(102L, sillas,
        "Bancos para taller", 50, 0, true);
    NecesidadMaterial nCerrada = crearNecesidad(103L, sillas,
        "Sillas escolares completas", 10, 10, false);
    e2.agregarNecesidad(nParcial);
    e2.agregarNecesidad(nCerrada);

    CompatibilidadSemantica algoritmo = new CompatibilidadSemantica();
    RankingNecesidades ranking = algoritmo.asignar(donacion, List.of(e1, e2));

    assertEquals(TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA, ranking.getTipoAlgoritmo());
    assertEquals(2, ranking.getItems().size());
    assertEquals(101L, ranking.getItems().get(0).getNecesidad().getId());
    assertTrue(ranking.getItems().get(0).getPuntaje() > ranking.getItems().get(1).getPuntaje());
  }

  @Test
  @DisplayName("PrioridadSubatendidos asigna mayor score a entidades con menos donaciones recientes")
  void prioridadSubatendidosCalculaInversoDeDonaciones() {
    Subcategoria sillas = new Subcategoria("Sillas y Bancos", null, 30L);
    Bien bien = new Bien(1L, "Sillas", null, "unidades", 10, sillas, false, true, null);
    DonacionSegmentada donacion =
        new DonacionSegmentada(LocalDate.now(), List.of(bien), sillas, 2L);

    EntidadBeneficiaria atendida = new EntidadBeneficiaria("Atendida", new Ubicacion());
    atendida.setId(1L);
    atendida.agregarNecesidad(crearNecesidad(11L, sillas, "Sillas", 20, 0, false));

    EntidadBeneficiaria subatendida = new EntidadBeneficiaria("Subatendida", new Ubicacion());
    subatendida.setId(2L);
    subatendida.agregarNecesidad(crearNecesidad(12L, sillas, "Sillas", 20, 0, false));

    DonacionSegmentadaRepository repo = mock(DonacionSegmentadaRepository.class);
    when(repo.contarDonacionesUltimoTrimestreExcluyendoEstados(eq(1L), any(), any()))
        .thenReturn(10);
    when(repo.contarDonacionesUltimoTrimestreExcluyendoEstados(eq(2L), any(), any()))
        .thenReturn(0);

    PrioridadSubatendidos algoritmo = new PrioridadSubatendidos(repo, 0.10);
    RankingNecesidades ranking = algoritmo.asignar(donacion, List.of(atendida, subatendida));

    assertEquals(2, ranking.getItems().size());
    assertEquals(12L, ranking.getItems().get(0).getNecesidad().getId());
    assertEquals(1.0, ranking.getItems().get(0).getPuntaje(), 0.001);
    assertEquals(0.5, ranking.getItems().get(1).getPuntaje(), 0.001);
  }

  @Test
  @DisplayName("AsignadorDonaciones conserva ambos rankings y agrega COINCIDENCIAS cuando intersectan")
  void asignadorPreservaAmbosRankingsYDetectaConsenso() {
    Subcategoria sillas = new Subcategoria("Sillas y Bancos", null, 30L);
    Bien bien = new Bien(1L, "Sillas escolares", null, "unidades", 10, sillas, false, true, null);
    DonacionSegmentada donacion =
        new DonacionSegmentada(LocalDate.now(), List.of(bien), sillas, 2L);

    EntidadBeneficiaria e1 = new EntidadBeneficiaria("Escobar", new Ubicacion());
    e1.setId(1L);
    NecesidadMaterial compartida = crearNecesidad(201L, sillas, "Sillas escolares", 10, 0, false);
    e1.agregarNecesidad(compartida);

    DonacionSegmentadaRepository repo = mock(DonacionSegmentadaRepository.class);
    when(repo.contarDonacionesUltimoTrimestreExcluyendoEstados(eq(1L), any(), any())).thenReturn(0);

    AsignadorDonaciones asignador = new AsignadorDonaciones(
        List.of(new PrioridadSubatendidos(repo), new CompatibilidadSemantica()));

    List<RankingNecesidades> rankings = asignador.asignar(donacion, List.of(e1));

    assertEquals(3, rankings.size());
    assertEquals(TipoAlgoritmoAsignacion.COINCIDENCIAS, rankings.get(0).getTipoAlgoritmo());
    assertEquals(
        TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA, rankings.get(1).getTipoAlgoritmo());
    assertEquals(
        TipoAlgoritmoAsignacion.PRIORIDAD_SUBATENDIDOS, rankings.get(2).getTipoAlgoritmo());
    assertTrue(rankings.get(1).getItems().getFirst().isEnConsenso());
    assertTrue(rankings.get(2).getItems().getFirst().isEnConsenso());
  }

  @Test
  @DisplayName("AsignadorDonaciones preserva ambos rankings aun sin interseccion en Top 10")
  void asignadorSinCoincidenciasDevuelveSoloLosDosAlgoritmos() {
    Subcategoria sillas = new Subcategoria("Sillas", null, 30L);
    DonacionSegmentada donacion = new DonacionSegmentada(LocalDate.now(), List.of(), sillas, 3L);
    NecesidadMaterial n1 = crearNecesidad(1L, sillas, "Sillas A", 10, 0, false);
    NecesidadMaterial n2 = crearNecesidad(2L, sillas, "Sillas B", 10, 0, false);

    AlgoritmoAsignacion alg1 = new AlgoritmoAsignacion() {
      @Override
      public RankingNecesidades asignar(
          DonacionSegmentada d, List<EntidadBeneficiaria> entidades) {
        RankingNecesidades r = new RankingNecesidades();
        r.setDonacion(d);
        r.setTipoAlgoritmo(TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA);
        r.agregarItem(n1, 1, 0.9, "ok", false);
        return r;
      }

      @Override
      public TipoAlgoritmoAsignacion getTipo() {
        return TipoAlgoritmoAsignacion.COMPATIBILIDAD_SEMANTICA;
      }
    };

    AlgoritmoAsignacion alg2 = new AlgoritmoAsignacion() {
      @Override
      public RankingNecesidades asignar(
          DonacionSegmentada d, List<EntidadBeneficiaria> entidades) {
        RankingNecesidades r = new RankingNecesidades();
        r.setDonacion(d);
        r.setTipoAlgoritmo(TipoAlgoritmoAsignacion.PRIORIDAD_SUBATENDIDOS);
        r.agregarItem(n2, 1, 0.8, "ok", false);
        return r;
      }

      @Override
      public TipoAlgoritmoAsignacion getTipo() {
        return TipoAlgoritmoAsignacion.PRIORIDAD_SUBATENDIDOS;
      }
    };

    List<RankingNecesidades> rankings = new AsignadorDonaciones(List.of(alg1, alg2))
        .asignar(donacion, List.of());

    assertEquals(2, rankings.size());
    assertFalse(rankings.get(0).getItems().getFirst().isEnConsenso());
    assertFalse(rankings.get(1).getItems().getFirst().isEnConsenso());
  }

  @Test
  @DisplayName("Algoritmos excluyen necesidades cubiertas por donaciones en camino")
  void algoritmosExcluyenNecesidadesCubiertasConDonacionesEnCamino() {
    Subcategoria sillas = new Subcategoria("Sillas y Bancos", null, 30L);
    Bien bien = new Bien(1L, "Sillas", null, "unidades", 10, sillas, false, true, null);
    DonacionSegmentada donacion =
        new DonacionSegmentada(LocalDate.now(), List.of(bien), sillas, 99L);

    EntidadBeneficiaria entidad = new EntidadBeneficiaria("Escobar", new Ubicacion());
    entidad.setId(17L);
    NecesidadMaterial cubiertaEnCamino =
        crearNecesidad(501L, sillas, "Sillas cubiertas en camino", 30, 15, false);
    NecesidadMaterial disponible =
        crearNecesidad(502L, sillas, "Sillas abiertas", 30, 10, false);
    entidad.agregarNecesidad(cubiertaEnCamino);
    entidad.agregarNecesidad(disponible);

    DonacionSegmentadaRepository repo = mock(DonacionSegmentadaRepository.class);
    when(repo.contarDonacionesUltimoTrimestreExcluyendoEstados(eq(17L), any(), any()))
        .thenReturn(0);
    when(repo.sumarCantidadesComprometidasPorNecesidades(any(), any()))
        .thenReturn(List.of(
            new Object[] {501L, 15L},
            new Object[] {502L, 5L}));

    CompatibilidadSemantica semantica = new CompatibilidadSemantica(repo, 0.40, 0.40, 0.20);
    PrioridadSubatendidos subatendidos = new PrioridadSubatendidos(repo, 0.10);

    RankingNecesidades rankSem = semantica.asignar(donacion, List.of(entidad));
    RankingNecesidades rankSub = subatendidos.asignar(donacion, List.of(entidad));

    assertEquals(1, rankSem.getItems().size());
    assertEquals(502L, rankSem.getItems().getFirst().getNecesidad().getId());
    assertEquals(1, rankSub.getItems().size());
    assertEquals(502L, rankSub.getItems().getFirst().getNecesidad().getId());
  }

  private NecesidadMaterial crearNecesidad(
      Long id,
      Subcategoria subcategoria,
      String descripcion,
      int solicitada,
      int recibida,
      boolean recurrente) {
    NecesidadMaterial necesidad = new NecesidadMaterial();
    necesidad.setId(id);
    necesidad.setNombre(descripcion);
    necesidad.setDescripcion(descripcion);
    necesidad.setSubcategoria(subcategoria);
    necesidad.setCantidadSolicitada(solicitada);
    necesidad.setCantidadRecibida(recibida);
    necesidad.setEsRecurrente(recurrente);
    return necesidad;
  }
}
