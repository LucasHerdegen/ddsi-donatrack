package com.donatrack.serviciologistica.domain.entregas.estados;

import java.util.Arrays;
import java.util.List;

public class Estados
{
  private static List<Estado> estados;

  static
  {
    var pendiente = new Estado(TipoEstado.PENDIENTE);
    var enTraslado = new Estado(TipoEstado.EN_TRASLADO);
    var entregada = new Estado(TipoEstado.ENTREGADA);
    var noRecibida = new Estado(TipoEstado.NO_RECIBIDA);

    pendiente.agregarPosibleEstado(TipoEstado.EN_TRASLADO, enTraslado);
    enTraslado.agregarPosibleEstado(TipoEstado.ENTREGADA, entregada);
    enTraslado.agregarPosibleEstado(TipoEstado.NO_RECIBIDA, noRecibida);
    noRecibida.agregarPosibleEstado(TipoEstado.PENDIENTE, pendiente);

    estados = Arrays.asList(pendiente, enTraslado, entregada, noRecibida);
  }

  private Estados()
  {
  }

  public static Estado getEstado(TipoEstado tipoEstado)
  {
    return estados.stream().filter(e -> e.getTipoEstado() == tipoEstado).findFirst().orElse(null);
  }
}
