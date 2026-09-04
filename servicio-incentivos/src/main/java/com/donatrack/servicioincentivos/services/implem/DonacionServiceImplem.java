package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.donante.ResultadoDonacion;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.dto.NotificationRequest;
import com.donatrack.servicioincentivos.dto.TipoUser;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.services.DonacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DonacionServiceImplem implements DonacionService {

  private final DonanteRepository donanteRepository;
  private final AmqpTemplate rabbitTemplate;

  @Value("${donatrack.events.exchange}")
  private String exchange;

  @Value("${donatrack.events.routing-keys.nueva-notificacion}")
  private String routingKey;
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
    procesarResultadoDonacion(resultado, donante);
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

    ResultadoDonacion resultado = donante.donacionEntregada(donacionId, request.entidadBeneficiariaId());
    procesarResultadoDonacion(resultado, donante);
    notificar(resultado, request.donanteId());
  }

  public void procesarResultadoDonacion(ResultadoDonacion resultado, Donante donante){
    if (resultado.misionCompletada() != null) {//si la misions e completa
      donante.completarMision();
      if(resultado.categoriaSuperada() != null){
        String nuevaCat = donanteRepository.siguienteCategoria(resultado.categoriaSuperada());
        donante.getCategoria().cambiarCategoria(nuevaCat);
        //se sube de dategoria. esto pasa cuando id de sig mision es null
      }
      Mision Nuevamision = donanteRepository.proximaMision(donante.getCategoria());
      //se actualiza la mision actual, si es null tambiens e actualiza ya que se debe
      // agarrar la del id 1 de la nueva cat
      donante.getCategoria().actualizarMisionActual(Nuevamision);
    }

  }

  public void notificar(ResultadoDonacion resultado, long donanteId){
    String mensaje= null;

    if (resultado.misionCompletada() != null) {
        mensaje= "¡Felicitaciones! Has cumplido la misión "+ resultado.misionCompletada();
        enviarNotificacion(donanteId, mensaje);
    }
    if (resultado.categoriaSuperada() != null) {
      mensaje = "¡Felicitaciones! Ascendiste a categoría " + resultado.categoriaSuperada();
      enviarNotificacion(donanteId, mensaje);
    }
  }

  private void enviarNotificacion(long donanteId, String mensaje) {
    NotificationRequest notificationRequest = new NotificationRequest(donanteId, TipoUser.DONANTE, mensaje);
    rabbitTemplate.convertAndSend(exchange, routingKey, notificationRequest);
  }


}
