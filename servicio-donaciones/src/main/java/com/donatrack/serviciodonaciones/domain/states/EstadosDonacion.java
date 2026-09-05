package com.donatrack.serviciodonaciones.domain.states;

import java.util.Arrays;
import java.util.List;

public class EstadosDonacion
{
  private static final List<EstadoDonacion> estados;

  static
  {
    var enDeposito = new EstadoDonacion(TipoEstadoDonacion.EN_DEPOSITO);
    var asignacionRealizada = new EstadoDonacion(TipoEstadoDonacion.ASIGNACION_REALIZADA);
    var listaParaEntregar = new EstadoDonacion(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
    var enTraslado = new EstadoDonacion(TipoEstadoDonacion.EN_TRASLADO);
    var entregada = new EstadoDonacion(TipoEstadoDonacion.ENTREGADA);
    var vencida = new EstadoDonacion(TipoEstadoDonacion.VENCIDA);
    var entregaFallida = new EstadoDonacion(TipoEstadoDonacion.ENTREGA_FALLIDA);

    enDeposito.agregarPosibleEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA, asignacionRealizada);
    enDeposito.agregarPosibleEstado(TipoEstadoDonacion.VENCIDA, vencida);

    asignacionRealizada.agregarPosibleEstado(TipoEstadoDonacion.LISTA_PARA_ENTREGAR, listaParaEntregar);
    asignacionRealizada.agregarPosibleEstado(TipoEstadoDonacion.VENCIDA, vencida);

    listaParaEntregar.agregarPosibleEstado(TipoEstadoDonacion.EN_TRASLADO, enTraslado);
    listaParaEntregar.agregarPosibleEstado(TipoEstadoDonacion.VENCIDA, vencida);

    enTraslado.agregarPosibleEstado(TipoEstadoDonacion.ENTREGADA, entregada);
    enTraslado.agregarPosibleEstado(TipoEstadoDonacion.ENTREGA_FALLIDA, entregaFallida);
    enTraslado.agregarPosibleEstado(TipoEstadoDonacion.VENCIDA, vencida);

    entregaFallida.agregarPosibleEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA, asignacionRealizada);
    entregaFallida.agregarPosibleEstado(TipoEstadoDonacion.EN_DEPOSITO, enDeposito);
    entregaFallida.agregarPosibleEstado(TipoEstadoDonacion.VENCIDA, vencida);

    estados = Arrays.asList(enDeposito, asignacionRealizada, listaParaEntregar, enTraslado, entregada, vencida, entregaFallida);
  }

  private EstadosDonacion()
  {
  }

  public static EstadoDonacion getEstado(TipoEstadoDonacion tipoEstadoDonacion)
  {
    return estados.stream()
        .filter(e -> e.getTipoEstadoDonacion() == tipoEstadoDonacion)
        .findFirst()
        .orElse(null);
  }
}
