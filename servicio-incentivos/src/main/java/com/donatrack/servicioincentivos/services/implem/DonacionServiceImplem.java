package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.clients.NotificationClient;
import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.ResultadoDonacion;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.dto.NotificaionCategoriaResponse;
import com.donatrack.servicioincentivos.dto.NotificaionMisionResponse;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.services.DonacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DonacionServiceImplem implements DonacionService {

  private final DonanteRepository donanteRepository;
  private final NotificationClient notificationClient;
  @Override
  public DonacionResponse procesarEventoDonacion(DonacionEventoRequest request) {
    var donante = donanteRepository.getDonante(request.donanteId());

    if (donante == null) {
      throw new DonanteNotFoundException(request.donanteId());
    }

    Donacion donacion = new Donacion(
        request.donacionId(),
        null,
        request.categoriaBienes(),
        EstadoDonacion.EN_DEPOSITO,
        request.fecha(),
        request.cantidadItems()
    );

    ResultadoDonacion resultado= donante.nuevaDonacion(donacion);

    notificar(resultado, request.donanteId());

    return new DonacionResponse(
        donacion.getId(),
        donacion.getEntidadBeneficiariaId(),
        donacion.getCategoria(),
        donacion.getEstado().name(),
        donacion.getFecha(),
        donacion.getCantidadItems()
    );
  }

  @Override
  public void procesarDonacionEntregada(Long donacionId, DonacionEntregadaRequest request) {
    var donante = donanteRepository.getDonante(request.donanteId());

    if (donante == null) {
      throw new DonanteNotFoundException(request.donanteId());
    }

    Donacion donacion = new Donacion(
        donacionId,
        request.entidadBeneficiariaId(),
        request.categoriaBienes(),
        EstadoDonacion.ENTREGADA,
        request.fecha(),
        request.cantidadItems()
    );

    ResultadoDonacion resultado = donante.nuevaDonacion(donacion);
    notificar(resultado, request.donanteId());
  }

  public void notificar(ResultadoDonacion resultado, long donanteId){
    if (resultado.misionCompletada() != null) {
      notificationClient.enviarMisionCompletada(new NotificaionMisionResponse(donanteId, resultado.misionCompletada())
      );
    }
    if (resultado.nuevaCategoria() != null) {
      notificationClient.enviarCategoriaCompletada(new NotificaionCategoriaResponse(donanteId, resultado.nuevaCategoria())
      );
    }
  }


}
