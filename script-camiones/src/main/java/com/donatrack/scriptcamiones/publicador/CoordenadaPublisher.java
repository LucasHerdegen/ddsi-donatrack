package com.donatrack.scriptcamiones.publicador;

import com.donatrack.scriptcamiones.dto.CoordenadaMensaje;

public interface CoordenadaPublisher extends AutoCloseable {

  void publicar(CoordenadaMensaje mensaje);

  @Override
  void close();
}

