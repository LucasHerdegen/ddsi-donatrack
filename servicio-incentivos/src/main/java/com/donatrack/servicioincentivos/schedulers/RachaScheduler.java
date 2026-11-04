package com.donatrack.servicioincentivos.schedulers;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Component
public class RachaScheduler {

  private final DonanteRepository donanteRepository;

  public RachaScheduler(DonanteRepository donanteRepository) {
    this.donanteRepository = donanteRepository;
  }

  @Scheduled(cron = "0 0 0 1 * *")
  @Transactional
  public void actualizarRacha(){
    List<Donante> donantes = donanteRepository.getAllDonantes();
    donantes.forEach(donante -> this.sigueEnRacha(donante, LocalDate.now()));
  }

  public void sigueEnRacha(Donante donante, LocalDate fechaActual) {
    if (!donante.donoMes(fechaActual.minusMonths(1))) {
      donante.setInicioRacha(null);
     }

  }

}
