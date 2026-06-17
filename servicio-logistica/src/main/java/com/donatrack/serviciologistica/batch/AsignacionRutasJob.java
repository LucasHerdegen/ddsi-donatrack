package com.donatrack.serviciologistica.batch;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class AsignacionRutasJob implements BatchJob {

  private final EntregasRepository entregasRepo;
  private final CamionRepository camionRepo;
  private final AtomicBoolean ejecutando = new AtomicBoolean(false);
  private final static double maximoLotes = 100.0;

  public AsignacionRutasJob(
      EntregasRepository entregasRepo,
      CamionRepository camionRepo
  ) {
    this.entregasRepo = entregasRepo;
    this.camionRepo = camionRepo;
  }

  @Override
  public String getNombre() { return "Asignacion Rutas"; }

  @Override
  public BatchJobResult ejecutar()
  {
    if (!ejecutando.compareAndSet(false, true)) {
      var ahora = LocalDateTime.now();
      return new BatchJobResult(
          getNombre(), ahora, ahora, 0, 0, false,
          "Job omitido, ya hay una ejecucion en curso"
      );
    }

    var inicio = LocalDateTime.now();
    int procesados = 0;
    int errores = 0;

    // AVISO, HAY COSAS COMENTADAS PQ SE USAN CUANDO SE INTEGRE LA LLAMADA A LA API EXTERNA, EL Q LO TOCA LO MATO!!!!

    try
    {
      var entregasPendientes = entregasRepo.getEntregas(e -> e.getEstado().getTipoEstado() == TipoEstado.PENDIENTE);
      var camionesDisponibles = camionRepo.getCamionesDisponibles();

      if (entregasPendientes == null || entregasPendientes.isEmpty() ||
          camionesDisponibles == null || camionesDisponibles.isEmpty()) {
        return null;
      }
      if (entregasPendientes.size() <= maximoLotes) {
        // TODO: llamada a la api externa


      } else {
        int cantidadSublistasEntregas = (int) Math.ceil((double) entregasPendientes.size() / maximoLotes);

        int cantidadSublistasCamiones = Math.min(cantidadSublistasEntregas, camionesDisponibles.size());

        // List<List<Entrega>> lotesEntregas = dividirEquitativamente(entregasPendientes, cantidadSublistasEntregas);

        // lotesEntregas = lotesEntregas.subList(0, cantidadSublistasCamiones);

        // List<List<Camion>> lotesCamiones = dividirEquitativamente(camionesDisponibles, cantidadSublistasCamiones);

        for (int i = 0; i < cantidadSublistasCamiones; i++) {
          // List<Entrega> loteEntregas = lotesEntregas.get(i);
          // List<Camion> loteCamiones  = lotesCamiones.get(i);

          // TODO: llamada a la api externa
        }
      }
    } finally {
      ejecutando.set(false);
    }
    var fin = LocalDateTime.now();
    return new BatchJobResult(
        getNombre(), inicio, fin, procesados, errores,
        true,
        String.format("Asignacion completada: %d procesadas, %d errores",
            procesados, errores)
    );
  }

  // Suprimo el warning de que nunca es llamada pq si lo va a ser cuando sea implementada la api externa asi q no jodan
  @edu.umd.cs.findbugs.annotations.SuppressFBWarnings("UPM_UNCALLED_PRIVATE_METHOD")
  private <T> List<List<T>> dividirEquitativamente(List<T> lista, int particiones) {
    List<List<T>> resultado = new ArrayList<>();

    if (particiones <= 0 || lista.isEmpty()) {
      return resultado;
    }

    int baseSize = lista.size() / particiones;
    int resto = lista.size() % particiones;

    int offset = 0;
    for (int i = 0; i < particiones; i++) {
      int size = baseSize + (i < resto ? 1 : 0);

      if (size > 0) {
        resultado.add(lista.subList(offset, offset + size));
      } else {
        resultado.add(new ArrayList<>());
      }

      offset += size;
    }

    return resultado;
  }
}
