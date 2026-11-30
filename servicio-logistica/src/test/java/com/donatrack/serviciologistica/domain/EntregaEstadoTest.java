package com.donatrack.serviciologistica.domain;

import com.donatrack.serviciologistica.domain.entregas.Bien;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.exceptions.InvalidTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class EntregaEstadoTest
{

  @Mock
  private Bien bienMock;

  private Entrega entrega;

  @BeforeEach
  void setUp()
  {
    entrega = new Entrega(List.of(bienMock), "Destino 123", 1L, 2L);
  }

  @Test
  void testEstadoInicial()
  {
    assertThat(entrega.getTipoEstado()).isEqualTo(TipoEstado.PENDIENTE);
  }

  @Test
  void testTransicionPendienteAEnTraslado()
  {
    entrega.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    assertThat(entrega.getTipoEstado()).isEqualTo(TipoEstado.EN_TRASLADO);
  }

  @Test
  void testTransicionEnTrasladoAEntregada()
  {
    entrega.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    entrega.pasarSiguienteEstado(TipoEstado.ENTREGADA);

    assertThat(entrega.getTipoEstado()).isEqualTo(TipoEstado.ENTREGADA);
  }

  @Test
  void testTransicionEnTrasladoANoRecibida()
  {
    entrega.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    entrega.pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);

    assertThat(entrega.getTipoEstado()).isEqualTo(TipoEstado.NO_RECIBIDA);
  }

  @Test
  void testTransicionNoRecibidaADevueltaDepositoYReactivacionPendiente()
  {
    entrega.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    entrega.pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);
    entrega.pasarSiguienteEstado(TipoEstado.DEVUELTA_DEPOSITO);

    assertThat(entrega.getTipoEstado()).isEqualTo(TipoEstado.DEVUELTA_DEPOSITO);

    entrega.pasarSiguienteEstado(TipoEstado.PENDIENTE);
    assertThat(entrega.getTipoEstado()).isEqualTo(TipoEstado.PENDIENTE);
  }

  @Test
  void testTransicionInvalidaNoRecibidaAPendienteDirecta()
  {
    entrega.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    entrega.pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);

    assertThatThrownBy(() -> entrega.pasarSiguienteEstado(TipoEstado.PENDIENTE))
        .isInstanceOf(InvalidTransitionException.class)
        .hasMessageContaining(
            "No se puede cambiar el estado de la entrega de «Entrega fallida» "
                + "a «Lista para entregar».");
  }

  @Test
  void testTransicionInvalidaPendienteAEntregada()
  {
    assertThatThrownBy(() -> entrega.pasarSiguienteEstado(TipoEstado.ENTREGADA))
        .isInstanceOf(InvalidTransitionException.class)
        .hasMessageContaining(
            "No se puede cambiar el estado de la entrega de «Lista para entregar» a «Entregada».");
  }

  @Test
  void testTransicionInvalidaPendienteANoRecibida()
  {
    assertThatThrownBy(() -> entrega.pasarSiguienteEstado(TipoEstado.NO_RECIBIDA))
        .isInstanceOf(InvalidTransitionException.class)
        .hasMessageContaining(
            "No se puede cambiar el estado de la entrega de «Lista para entregar» "
                + "a «Entrega fallida».");
  }

  @Test
  void testTransicionInvalidaDesdeEntregada()
  {
    entrega.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
    entrega.pasarSiguienteEstado(TipoEstado.ENTREGADA);

    assertThatThrownBy(() -> entrega.pasarSiguienteEstado(TipoEstado.PENDIENTE))
        .isInstanceOf(InvalidTransitionException.class);

    assertThatThrownBy(() -> entrega.pasarSiguienteEstado(TipoEstado.EN_TRASLADO))
        .isInstanceOf(InvalidTransitionException.class);
  }
}
