package com.donatrack.serviciodonaciones.domain;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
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
    Donante donante = mock(Donante.class);
    donacion = new DonacionSegmentada(LocalDate.now(), donante, "Donacion de prueba", new ArrayList<>(), null);
    entidadBeneficiaria = new EntidadBeneficiaria("Galeno", "Bogota", null);
  }

  @Test
  @DisplayName("Una donación nueva debe estar En Depósito")
  void testEstadoInicial()
  {
    assertThat(donacion.getEstado()).isInstanceOf(EnDeposito.class);
  }

  @Test
  @DisplayName("De En Depósito se puede pasar a Asignación Realizada")
  void testTransicionAsignar()
  {
    donacion.asignar(entidadBeneficiaria);
    assertThat(donacion.getEstado()).isInstanceOf(AsignacionRealizada.class);
  }

  @Test
  @DisplayName("De Asignación Realizada se puede pasar a Lista Para Entregar")
  void testTransicionPreparar()
  {
    donacion.asignar(entidadBeneficiaria);
    donacion.preparar();
    assertThat(donacion.getEstado()).isInstanceOf(ListaParaEntregar.class);
  }

  @Test
  @DisplayName("De Lista Para Entregar se puede pasar a En Traslado")
  void testTransicionDespachar()
  {
    donacion.asignar(entidadBeneficiaria);
    donacion.preparar();
    donacion.despachar();
    assertThat(donacion.getEstado()).isInstanceOf(EnTraslado.class);
  }

  @Test
  @DisplayName("De En Traslado se puede pasar a Entregada")
  void testTransicionEntregar()
  {
    donacion.asignar(entidadBeneficiaria);
    donacion.preparar();
    donacion.despachar();
    donacion.entregar();
    assertThat(donacion.getEstado()).isInstanceOf(Entregada.class);
  }

  @Test
  @DisplayName("De En Traslado se puede pasar a Entrega Fallida")
  void testTransicionFallar()
  {
    donacion.asignar(entidadBeneficiaria);
    donacion.preparar();
    donacion.despachar();
    donacion.registrarFalla("Nadie en casa");
    assertThat(donacion.getEstado()).isInstanceOf(EntregaFallida.class);
    assertThat(donacion.getJustificacion()).isEqualTo("Nadie en casa");
  }

  @Test
  @DisplayName("De En Depósito se puede pasar a Vencida")
  void testTransicionVencer()
  {
    donacion.marcarVencida();
    assertThat(donacion.getEstado()).isInstanceOf(Vencida.class);
  }

  @Test
  @DisplayName("No se puede pasar a Asignación Realizada desde En Traslado")
  void testTransicionInvalida()
  {
    donacion.asignar(entidadBeneficiaria);
    donacion.preparar();
    donacion.despachar();
    assertThatThrownBy(() -> donacion.asignar(entidadBeneficiaria))
        .isInstanceOf(InvalidTransitionException.class);
  }

  @Test
  @DisplayName("De Entrega Fallida se puede volver a Asignar")
  void testTransicionDesdeFallaAAsignar()
  {
    donacion.asignar(entidadBeneficiaria);
    donacion.preparar();
    donacion.despachar();
    donacion.registrarFalla("Nadie en casa");

    donacion.asignar(entidadBeneficiaria);
    assertThat(donacion.getEstado()).isInstanceOf(AsignacionRealizada.class);
  }

  @Test
  @DisplayName("De Asignación Realizada se puede marcar como Vencida")
  void testVencerDesdeAsignada()
  {
    donacion.asignar(entidadBeneficiaria);

    donacion.marcarVencida();
    assertThat(donacion.getEstado()).isInstanceOf(Vencida.class);
  }

  @Test
  @DisplayName("De Lista Para Entregar se puede marcar como Vencida")
  void testVencerDesdeListaParaEntregar()
  {
    donacion.asignar(entidadBeneficiaria);
    donacion.preparar();

    donacion.marcarVencida();
    assertThat(donacion.getEstado()).isInstanceOf(Vencida.class);
  }

  @Test
  @DisplayName("De Entrega Fallida se puede marcar como Vencida")
  void testVencerDesdeEntregaFallida()
  {
    donacion.asignar(entidadBeneficiaria);
    donacion.preparar();
    donacion.despachar();
    donacion.registrarFalla("Nadie en casa");

    donacion.marcarVencida();
    assertThat(donacion.getEstado()).isInstanceOf(Vencida.class);
  }
}
