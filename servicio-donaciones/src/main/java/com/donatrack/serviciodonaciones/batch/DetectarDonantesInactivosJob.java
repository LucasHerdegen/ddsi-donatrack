package com.donatrack.serviciodonaciones.batch;

import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.events.DonanteInactivoEvent;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.DonanteRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class DetectarDonantesInactivosJob implements BatchJob
{

  private final DonanteRepository donanteRepository;
  private final DonacionEntranteRepository donacionEntranteRepository;
  private final ApplicationEventPublisher eventPublisher;
  private final AtomicBoolean ejecutando = new AtomicBoolean(false);

  public DetectarDonantesInactivosJob(DonanteRepository donanteRepository,
                                      DonacionEntranteRepository donacionEntranteRepository,
                                      ApplicationEventPublisher eventPublisher)
  {
    this.donanteRepository = donanteRepository;
    this.donacionEntranteRepository = donacionEntranteRepository;
    this.eventPublisher = eventPublisher;
  }

  @Override
  public String getNombre()
  {
    return "detectar-donantes-inactivos";
  }

  @Override
  public BatchJobResult ejecutar()
  {
    if (!ejecutando.compareAndSet(false, true))
    {
      var ahora = LocalDateTime.now();
      return new BatchJobResult(
          getNombre(), ahora, ahora, 0, 0, false,
          "Job omitido, ya hay una ejecucion en curso"
      );
    }
    var inicio = LocalDateTime.now();
    int procesados = 0;
    int errores = 0;

    try
    {
      LocalDate fechaLimite = LocalDate.now().minusDays(20);
      List<Donante> donantes = donanteRepository.findAll();

      for (Donante donante : donantes)
      {
        boolean hasRecent = donacionEntranteRepository.findAll().stream()
            .filter(d -> d.getDonante() != null && d.getDonante().getId().equals(donante.getId()))
            .anyMatch(d -> d.getDonacionesSegmentadas().stream()
                .anyMatch(seg -> seg.getFechaIngreso() != null && !seg.getFechaIngreso().isBefore(fechaLimite)));

        if (!hasRecent)
        {
          eventPublisher.publishEvent(new DonanteInactivoEvent(donante.getId(), 20));
          procesados++;
        }
      }
    } catch (RuntimeException e)
    {
      errores++;
    } finally
    {
      ejecutando.set(false);
    }

    var fin = LocalDateTime.now();
    return new BatchJobResult(
        getNombre(), inicio, fin, procesados, errores,
        true,
        String.format("Deteccion completada: %d donantes inactivos encontrados", procesados)
    );
  }
}
