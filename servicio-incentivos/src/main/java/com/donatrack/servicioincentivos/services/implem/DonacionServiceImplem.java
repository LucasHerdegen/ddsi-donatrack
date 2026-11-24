package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.dto.CategoriaCambiadaEvento;
import com.donatrack.servicioincentivos.dto.DonacionAsignadaEvento;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionFallidaEvento;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.dto.InsigniaObtenidaEvento;
import com.donatrack.servicioincentivos.dto.MisionCumplidaEvento;
import com.donatrack.servicioincentivos.exceptions.DonacionNotFoundException;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.InsigniaJpaRepository;
import com.donatrack.servicioincentivos.repositories.categoriaDonateJpaRepository;
import com.donatrack.servicioincentivos.services.DonacionService;
import com.donatrack.servicioincentivos.services.NotificacionInsigniaN8nService;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@RequiredArgsConstructor
public class DonacionServiceImplem implements DonacionService {

  private static final Logger log = LoggerFactory.getLogger(DonacionServiceImplem.class);

  private final DonanteRepository donanteRepository;
  private final AmqpTemplate rabbitTemplate;
  private final categoriaDonateJpaRepository categoriaDonateJpaRepository;
  private final NotificacionInsigniaN8nService notificacionInsigniaN8nService;
  private final InsigniaJpaRepository insigniaJpaRepository;

  @Value("${donatrack.events.exchange}")
  private String exchange;

  @Value("${donatrack.events.routing-keys.incentivos-mision-cumplida}")
  private String routingKeyMisionCumplida;

  @Value("${donatrack.events.routing-keys.incentivos-insignia}")
  private String routingKeyInsignia;

  @Value("${donatrack.events.routing-keys.incentivos-categoria}")
  private String routingKeyCategoria;

  @Override
  @Transactional
  public DonacionResponse procesarEventoDonacion(DonacionEventoRequest request) {
    Donante donante = donanteRepository.getDonante(request.donanteId());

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

    Mision misionCumplida = donante.nuevaDonacion(donacion);
    guardarYNotificarSiCorresponde(donante, misionCumplida);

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
  @Transactional
  public void procesarDonacionEntregada(Long donacionId, DonacionEntregadaRequest request) {
    Long id = donacionId != null ? donacionId : (request != null ? request.donacionId() : null);
    Long donanteId = request != null ? request.donanteId() : null;
    Long entidadId = request != null ? request.entidadBeneficiariaId() : null;

    Donante donante = null;
    if (donanteId != null) {
      donante = donanteRepository.getDonante(donanteId);
      if (donante != null && !donante.tieneDonacion(id)) {
        int items = request.cantidadItems() > 0 ? request.cantidadItems() : 1;
        LocalDate fecha = request.fecha() != null ? request.fecha() : LocalDate.now();
        Donacion donacionFaltante = new Donacion(
            id,
            entidadId,
            request.categoriaBienes(),
            EstadoDonacion.EN_DEPOSITO,
            fecha,
            items);
        donante.registrarDonacionAsignadaSiFalta(donacionFaltante);
      }
    }

    if (donante == null) {
      donante = donanteDeLaDonacion(id, donanteId);
    }

    Mision misionCumplida = donante.donacionEntregada(id, entidadId);
    guardarYNotificarSiCorresponde(donante, misionCumplida);
  }

  @Override
  @Transactional
  public void procesarDonacionAsignada(DonacionAsignadaEvento evento) {
    if (evento == null || evento.donacionId() == null) {
      return;
    }
    Donante donante = donanteRepository.getDonante(evento.donanteId());
    if (donante != null && !donante.tieneDonacion(evento.donacionId())) {
      Donacion donacionFaltante = new Donacion(
          evento.donacionId(),
          evento.entidadBeneficiariaId(),
          null,
          EstadoDonacion.EN_DEPOSITO,
          LocalDate.now(),
          1);
      donante.registrarDonacionAsignadaSiFalta(donacionFaltante);
      donanteRepository.guardar(donante);
      return;
    }
    donante = donanteDeLaDonacion(evento.donacionId(), evento.donanteId());
    donante.asignarEntidadBeneficiaria(evento.donacionId(), evento.entidadBeneficiariaId());
    donanteRepository.guardar(donante);
  }

  @Override
  @Transactional
  public void procesarDonacionFallida(DonacionFallidaEvento evento) {
    if (evento == null || evento.donacionId() == null) {
      return;
    }
    Donante donante = donanteRepository.getDonantePorDonacion(evento.donacionId());
    if (donante == null) {
      log.debug("Donación {} no encontrada al procesar donacion.fallida", evento.donacionId());
      return;
    }
    if (donante.donacionFallida(evento.donacionId())) {
      donanteRepository.guardar(donante);
    }
  }

  private Donante donanteDeLaDonacion(Long donacionId, Long donanteId) {
    Donante donante = donanteRepository.getDonante(donanteId);
    if (donante == null || !donante.tieneDonacion(donacionId)) {
      donante = donanteRepository.getDonantePorDonacion(donacionId);
    }
    if (donante == null) {
      throw new DonacionNotFoundException(donacionId);
    }
    return donante;
  }

  private void guardarYNotificarSiCorresponde(Donante donante, Mision misionCumplida) {
    if (misionCumplida == null) {
      donanteRepository.guardar(donante);
      return;
    }

    Set<Long> idsInsigniasPrevias = donante.getInsigniasObtenidas().stream()
        .map(Insignia::getId)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());

    Insignia otorgada = donante.completarMision(misionCumplida);
    Mision siguiente = donanteRepository.getMision(misionCumplida.getSigMisionId());
    String nombreNuevaCategoria = null;

    if (siguiente == null) {
      donante.setMisionActual(null);
    } else {
      nombreNuevaCategoria = promoverCategoriaSiCorresponde(donante, siguiente);
      donante.setMisionActual(siguiente);
    }

    Donante guardado = donanteRepository.guardar(donante);
    Donante persistido = guardado != null ? guardado : donante;
    Insignia insigniaPersistida =
        resolverInsigniaPersistida(persistido, otorgada, idsInsigniasPrevias);

    notificarMision(persistido, misionCumplida);
    notificarInsignia(persistido, insigniaPersistida);
    if (nombreNuevaCategoria != null) {
      notificarCategoria(persistido, nombreNuevaCategoria);
    }
  }

  private Insignia resolverInsigniaPersistida(
      Donante persistido, Insignia otorgada, Set<Long> idsInsigniasPrevias) {
    if (otorgada == null || otorgada.getId() != null) {
      return otorgada;
    }
    return persistido.getInsigniasObtenidas().stream()
        .filter(i -> i.getId() != null && !idsInsigniasPrevias.contains(i.getId()))
        .max(Comparator.comparingLong(Insignia::getId))
        .orElse(otorgada);
  }

  private String promoverCategoriaSiCorresponde(Donante donante, Mision siguiente) {
    CategoriaDonante categoriaActual = donante.getCategoria();
    CategoriaDonante categoriaSiguiente = siguiente.getCategoriaDonante();
    if (categoriaSiguiente == null) {
      return null;
    }
    if (categoriaActual != null && categoriaActual.getIdCat() == categoriaSiguiente.getIdCat()) {
      return null;
    }
    CategoriaDonante nueva = categoriaDonateJpaRepository.findById(categoriaSiguiente.getIdCat())
        .orElse(categoriaSiguiente);
    donante.setCategoria(nueva);
    return nueva.getNombre();
  }

  private void notificarMision(Donante donante, Mision mision) {
    publicarDespuesDelCommit(
        routingKeyMisionCumplida,
        new MisionCumplidaEvento(donante.getId(), mision.getNombre()));
  }

  private void notificarInsignia(Donante donante, Insignia insignia) {
    if (insignia == null) {
      return;
    }
    InsigniaObtenidaEvento eventoBase = new InsigniaObtenidaEvento(
        donante.getId(),
        donante.getNombre(),
        insignia.getNombre(),
        insignia.getDescripcion(),
        insignia.getFoto());
    ejecutarDespuesDelCommit(() -> {
      String urlPublicacion = notificacionInsigniaN8nService.publicarInsignia(eventoBase)
          .orElse(null);
      if (urlPublicacion != null
          && !urlPublicacion.isBlank()
          && insigniaJpaRepository != null) {
        if (insignia.getId() == null) {
          log.warn("No se pudo persistir urlPublicacion porque la insignia '{}' del donante {} "
              + "no tiene ID asignado", insignia.getNombre(), donante.getId());
        } else {
          try {
            insigniaJpaRepository.actualizarUrlPublicacion(
                insignia.getId(), urlPublicacion.trim());
          } catch (RuntimeException ex) {
            log.warn("No se pudo persistir urlPublicacion para insignia {}: {}",
                insignia.getId(), ex.getMessage());
          }
        }
      }
      InsigniaObtenidaEvento eventoFinal = eventoBase.conUrlPublicacion(urlPublicacion);
      rabbitTemplate.convertAndSend(exchange, routingKeyInsignia, eventoFinal);
    });
  }

  private void notificarCategoria(Donante donante, String categoria) {
    publicarDespuesDelCommit(
        routingKeyCategoria,
        new CategoriaCambiadaEvento(donante.getId(), categoria));
  }

  private void publicarDespuesDelCommit(String routingKey, Object evento) {
    ejecutarDespuesDelCommit(() -> rabbitTemplate.convertAndSend(exchange, routingKey, evento));
  }

  private void ejecutarDespuesDelCommit(Runnable accion) {
    if (!TransactionSynchronizationManager.isSynchronizationActive()) {
      accion.run();
      return;
    }
    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
      @Override
      public void afterCommit() {
        accion.run();
      }
    });
  }
}
