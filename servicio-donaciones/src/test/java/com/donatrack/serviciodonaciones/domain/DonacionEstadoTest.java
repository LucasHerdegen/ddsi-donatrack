package com.donatrack.serviciodonaciones.domain;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.states.*;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;


public class DonacionEstadoTest
{
  private DonacionSegmentada donacion;
  private EntidadBeneficiaria entidadBeneficiaria;

  @BeforeEach
  void setUp()
  {
    donacion = new DonacionSegmentada(LocalDate.now(), new ArrayList<>(), null);
    entidadBeneficiaria = new EntidadBeneficiaria("Galeno", new Ubicacion(-34.0, -58.0, "Bogota"));
  }

  @Test
  @DisplayName("Una donación nueva debe estar En Depósito")
  void testEstadoInicial()
  {
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.EN_DEPOSITO);
  }

  @Test
  @DisplayName("De En Depósito se puede pasar a Asignación Realizada")
  void testTransicionAsignar()
  {
    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.ASIGNACION_REALIZADA);
  }

  @Test
  @DisplayName("De Asignación Realizada se puede pasar a Lista Para Entregar")
  void testTransicionPreparar()
  {
    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    donacion.pasarEstado(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
  }

  @Test
  @DisplayName("De Lista Para Entregar se puede pasar a En Traslado")
  void testTransicionDespachar()
  {
    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    donacion.pasarEstado(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
    donacion.pasarEstado(TipoEstadoDonacion.EN_TRASLADO);
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.EN_TRASLADO);
  }

  @Test
  @DisplayName("De En Traslado se puede pasar a Entregada")
  void testTransicionEntregar()
  {
    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    donacion.pasarEstado(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
    donacion.pasarEstado(TipoEstadoDonacion.EN_TRASLADO);
    donacion.pasarEstado(TipoEstadoDonacion.ENTREGADA);
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.ENTREGADA);
  }

  @Test
  @DisplayName("De En Traslado se puede pasar a Entrega Fallida")
  void testTransicionFallar()
  {
    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    donacion.pasarEstado(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
    donacion.pasarEstado(TipoEstadoDonacion.EN_TRASLADO);
    donacion.setJustificacion("Nadie en casa");
    donacion.pasarEstado(TipoEstadoDonacion.ENTREGA_FALLIDA);
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.ENTREGA_FALLIDA);
    assertThat(donacion.getJustificacion()).isEqualTo("Nadie en casa");
  }

  @Test
  @DisplayName("De En Depósito se puede pasar a Vencida")
  void testTransicionVencer()
  {
    donacion.pasarEstado(TipoEstadoDonacion.VENCIDA);
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.VENCIDA);
  }

  @Test
  @DisplayName("No se puede pasar a Asignación Realizada desde En Traslado")
  void testTransicionInvalida()
  {
    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    donacion.pasarEstado(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
    donacion.pasarEstado(TipoEstadoDonacion.EN_TRASLADO);
    assertThatThrownBy(() -> donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA))
        .isInstanceOf(InvalidTransitionException.class);
  }

  @Test
  @DisplayName("De Entrega Fallida se puede volver a Asignar")
  void testTransicionDesdeFallaAAsignar()
  {
    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    donacion.pasarEstado(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
    donacion.pasarEstado(TipoEstadoDonacion.EN_TRASLADO);
    donacion.pasarEstado(TipoEstadoDonacion.ENTREGA_FALLIDA);

    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.ASIGNACION_REALIZADA);
  }

  @Test
  @DisplayName("De Asignación Realizada se puede marcar como Vencida")
  void testVencerDesdeAsignada()
  {
    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);

    donacion.pasarEstado(TipoEstadoDonacion.VENCIDA);
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.VENCIDA);
  }

  @Test
  @DisplayName("De Lista Para Entregar se puede marcar como Vencida")
  void testVencerDesdeListaParaEntregar()
  {
    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    donacion.pasarEstado(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);

    donacion.pasarEstado(TipoEstadoDonacion.VENCIDA);
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.VENCIDA);
  }

  @Test
  @DisplayName("De Entrega Fallida se puede marcar como Vencida")
  void testVencerDesdeEntregaFallida()
  {
    donacion.pasarEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    donacion.pasarEstado(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
    donacion.pasarEstado(TipoEstadoDonacion.EN_TRASLADO);
    donacion.pasarEstado(TipoEstadoDonacion.ENTREGA_FALLIDA);

    donacion.pasarEstado(TipoEstadoDonacion.VENCIDA);
    assertThat(donacion.getEstado().getTipoEstadoDonacion()).isEqualTo(TipoEstadoDonacion.VENCIDA);
  }
}
