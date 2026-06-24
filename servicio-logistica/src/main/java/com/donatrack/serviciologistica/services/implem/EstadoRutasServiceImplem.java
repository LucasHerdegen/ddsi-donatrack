package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.services.EstadoRutasService;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class EstadoRutasServiceImplem implements EstadoRutasService {
  private final Map<String, String> memoriaEstados = new ConcurrentHashMap<>();
  public void registrarSolicitud(String requestId, String estado) {
    memoriaEstados.put(requestId, estado);
  }
  public String obtenerEstado(String requestId) {
    return memoriaEstados.get(requestId);
  }
  public void actualizarEstado(String requestId, String nuevoEstado) {
    if (memoriaEstados.containsKey(requestId)) {
      memoriaEstados.put(requestId, nuevoEstado);
    }
  }
}
