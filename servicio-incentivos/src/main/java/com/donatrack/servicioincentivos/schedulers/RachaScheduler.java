package com.donatrack.servicioincentivos.schedulers;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.List;

@Component
public class RachaScheduler {

  @Scheduled(cron = "0 0 0 1 * *")
  public void actualizarRacha(){
    List<Donante> donantes = List.of(); // TODO: obtener de servicio-donaciones;
    donantes.forEach(donante -> this.sigueEnRacha(donante, LocalDate.now()));
  }

  public void sigueEnRacha(Donante donante, LocalDate fechaActual) {
    if (!donante.donoMes(fechaActual)) {
      donante.setMesesEnRacha(0);
     }

  }

}
