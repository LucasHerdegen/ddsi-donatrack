package com.donatrack.servicionotificaciones.batch;

import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AvisoDonanteInactvoJob {
  private final DonanteService service;

  public AvisoDonanteInactvoJob(DonanteService service) {
    this.service = service;
  }


  @Scheduled(cron = "0 0 0 * * *")
  public void avisarDonantesInactivos() {
    service.notificarInactivos();
  }
}
