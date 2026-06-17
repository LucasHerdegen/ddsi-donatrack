package com.donatrack.serviciologistica.batch;

public interface BatchJob {
  String getNombre();
  BatchJobResult ejecutar();
}
