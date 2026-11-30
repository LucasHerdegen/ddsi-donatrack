package com.donatrack.scriptcamiones.cliente;

@FunctionalInterface
public interface Pausa {
  void esperarMillis(long millis) throws InterruptedException;
}

