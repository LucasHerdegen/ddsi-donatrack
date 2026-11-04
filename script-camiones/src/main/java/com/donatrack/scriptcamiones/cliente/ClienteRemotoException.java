package com.donatrack.scriptcamiones.cliente;

import java.io.IOException;

public class ClienteRemotoException extends IOException {

  public ClienteRemotoException(String mensaje) {
    super(mensaje);
  }

  public ClienteRemotoException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}

