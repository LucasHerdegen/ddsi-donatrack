package com.donatrack.serviciologistica.services;

public interface EstadoRutasService {
  public void registrarSolicitud(String requestId, String estado);

  public String obtenerEstado(String requestId);

  public void actualizarEstado(String requestId, String nuevoEstado);
}
