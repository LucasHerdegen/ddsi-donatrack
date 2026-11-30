package com.donatrack.serviciodonaciones.batch;

public interface BatchJob {
  String getNombre();
  BatchJobResult ejecutar();
}
