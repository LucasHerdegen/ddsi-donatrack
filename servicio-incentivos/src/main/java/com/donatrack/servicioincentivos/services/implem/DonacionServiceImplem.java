package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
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
import com.donatrack.servicioincentivos.repositories.MisionJpaRepository;
import com.donatrack.servicioincentivos.repositories.categoriaDonateJpaRepository;
import com.donatrack.servicioincentivos.services.DonacionService;
import com.donatrack.servicioincentivos.services.NotificacionInsigniaN8nService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DonacionServiceImplem implements DonacionService {

  private final DonanteRepository donanteRepository;
  private final MisionJpaRepository misionJpaRepository;
  private final AmqpTemplate rabbitTemplate;
  private final categoriaDonateJpaRepository categoriaDonateJpaRepository;
  private final NotificacionInsigniaN8nService notificacionInsigniaN8nService;

  @Value("${donatrack.events.exchange}")
  private String exchange;

  @Value("${donatrack.events.routing-keys.incentivos-mision-cumplida}")
  private String routingKeyMisionCumplida;

  @Value("${donatrack.events.routing-keys.incentivos-insignia}")
  private String routingKeyInsignia;

  @Value("${donatrack.events.routing-keys.incentivos-categoria}")
  private String routingKeyCategoria;

  //agregar colas aca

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

    Mision misionSuperada= donante.nuevaDonacion(donacion);
    if (misionSuperada != null){
      ResultadoDonacion resultado = procesarResultadoDonacion(misionSuperada, donante);
      notificarResultado(resultado, request.donanteId());
    }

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

    Mision misionSuperada = donante.donacionEntregada(donacionId, request.entidadBeneficiariaId());
    if (misionSuperada == null) return;
    ResultadoDonacion resultado = procesarResultadoDonacion(misionSuperada, donante);
    notificarResultado(resultado, request.donanteId());
  }

  public ResultadoDonacion procesarResultadoDonacion(Mision misionSuperada, Donante donante){
    String misionNombre = null;
    String categoriaNombre = null;
    if (misionSuperada != null){
      //si la mision se completa
      donante.completarMision(misionSuperada);
      notificacionInsigniaN8nService.publicarInsignia(
          donante.getNombre(),
          misionSuperada.getInsignia().getNombre(),
          misionSuperada.getInsignia().getDescripcion());
      this.notificarInsignea(donante.getId(), misionSuperada.getInsignia().getNombre());
      misionNombre= misionSuperada.getNombre();
      Mision Nuevamision = (misionSuperada.getSigMisionId() != null)
          ? misionJpaRepository.findById(misionSuperada.getSigMisionId())
              .orElseGet(() -> donanteRepository.getMision(misionSuperada.getSigMisionId()))
          : null;
      if (Nuevamision != null) {
        if (donante.getCategoria() != null && Nuevamision.getCategoriaDonante() != null
            && (donante.getCategoria().getIdCat() != Nuevamision.getCategoriaDonante().getIdCat()
                || !donante.getCategoria().getNombre().equalsIgnoreCase(Nuevamision.getCategoriaDonante().getNombre()))) {
          // Ascenso a la nueva categoría
          Optional<CategoriaDonante> categoriaNueva = categoriaDonateJpaRepository.findById(Nuevamision.getCategoriaDonante().getIdCat());
          CategoriaDonante cat = categoriaNueva.orElseGet(() -> new CategoriaDonante(Nuevamision.getCategoriaDonante()));
          cat.setMisionActual(Nuevamision);
          donante.setCategoria(cat);
          categoriaNombre = cat.getNombre();
        } else {
          // Misma categoría: actualiza a la nueva misión
          donante.setMisionActual(Nuevamision);
        }
      } else {
        donante.setMisionActual(null);
      }

    }
    return new ResultadoDonacion(misionNombre, categoriaNombre);
  }

  public void notificarResultado(ResultadoDonacion resultado, long donanteId){
    String mensaje;

    if (resultado.misionCompletada() != null) {
        mensaje= "¡Felicitaciones! Has cumplido la misión "+ resultado.misionCompletada();
        this.enviarNotificacion(donanteId, mensaje, routingKeyMisionCumplida);
    }
    if (resultado.categoriaSuperada() != null) {
      mensaje = "¡Felicitaciones! Ascendiste a categoría " + resultado.categoriaSuperada();
      this.enviarNotificacion(donanteId, mensaje, routingKeyCategoria);
    }
    
  }

  public void notificarInsignea(long donanteId, String nombreInsignia){
      String mensaje;
      if (nombreInsignia != null) {
        mensaje= "Has obtenido una nueva insignea: " + nombreInsignia;
        this.enviarNotificacion(donanteId, mensaje, routingKeyInsignia);
      }
  }

  private void enviarNotificacion(long donanteId, String mensaje, String routingKeyDestino) {
    NotificationRequest notificationRequest = new NotificationRequest(donanteId, TipoUser.DONANTE, mensaje);
    rabbitTemplate.convertAndSend(exchange, routingKeyDestino, notificationRequest);
  }


}
