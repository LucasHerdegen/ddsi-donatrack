package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.config.Deposito;
import com.donatrack.serviciologistica.domain.entregas.Bien;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.Parada;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.donaciones.DonacionAsignadaRequest;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.dtos.rutas.ParadaChoferDto;
import com.donatrack.serviciologistica.dtos.rutas.ParadaRutaDto;
import com.donatrack.serviciologistica.dtos.rutas.PuntoDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaChoferDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDiariaDto;
import com.donatrack.serviciologistica.events.EntregaConfirmadaEvent;
import com.donatrack.serviciologistica.events.EntregaFallidaEvent;
import com.donatrack.serviciologistica.events.EntregaIniciadaEvent;
import com.donatrack.serviciologistica.exceptions.EntregaNullException;
import com.donatrack.serviciologistica.exceptions.InvalidTransitionException;
import com.donatrack.serviciologistica.mappers.EntregasMapper;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.EntregasService;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class EntregasServiceImplem implements EntregasService {
  private final EntregasRepository entregasRepository;
  private final EntregasMapper entregasMapper;
  private final ApplicationEventPublisher eventPublisher;
  private final PublicadorService publicadorService;

  @Override
  public void crearEntregaConDonacion(DonacionAsignadaRequest donacion) {
    if (donacion == null || donacion.donacionId() == null) {
      return;
    }
    if (this.entregasRepository.getEntrega(donacion.donacionId()) != null) {
      return;
    }

    List<Bien> bienes = donacion.bienes().stream()
        .map(b -> new Bien(b.getDescripcion(), "", b.getMagnitud(), b.getCantidad()))
        .toList();

    Entrega entrega = new Entrega(
        donacion.donacionId(),
        donacion.donanteId(),
        bienes,
        donacion.destino(),
        donacion.latitud(),
        donacion.longitud(),
        donacion.pesoKg(),
        donacion.volumenM3(),
        donacion.entidadBeneficiariaId());
    entrega.setEntidadUsuarioId(donacion.entidadUsuarioId());

    this.entregasRepository.guardarEntrega(entrega);
  }

  @Override
  public void empezarTraslado(ObjectId entregaDiariaId) {
    EntregaDiaria entregaDiaria = this.entregasRepository.getEntregaDiaria(entregaDiariaId);

    if (entregaDiaria == null) {
      throw new EntregaNullException(
          "The EntregaDiaria with ID " + entregaDiariaId + " was not found");
    }

    List<Entrega> entregas = entregaDiaria.getEntregas();
    List<Entrega> pendientes = entregas.stream()
        .filter(e -> e != null
            && (e.getTipoEstado() == null || e.getTipoEstado() == TipoEstado.PENDIENTE))
        .toList();

    if (!entregas.isEmpty() && pendientes.isEmpty()) {
      throw new InvalidTransitionException(
          "La ruta no tiene entregas pendientes para iniciar el traslado");
    }

    pendientes.forEach(e -> {
      e.pasarSiguienteEstado(TipoEstado.EN_TRASLADO);
      this.entregasRepository.guardarEntrega(e);
      this.eventPublisher.publishEvent(new EntregaIniciadaEvent(e.getId()));
      publicadorService.publicarDonacionEnTraslado(e.getId());
    });
  }

  @Override
  public EntregaDto cargarFotos(Long entregaId, EntregaConfirmadaDto entregaConfirmadaDto) {
    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");
    }

    entrega.pasarSiguienteEstado(TipoEstado.ENTREGADA);
    entrega.agregarFotos(entregaConfirmadaDto.getFotos());
    entrega.setFechaEntregada(LocalDate.now());

    this.entregasRepository.guardarEntrega(entrega);

    this.eventPublisher.publishEvent(
        new EntregaConfirmadaEvent(entregaId, entregaConfirmadaDto.getFotos()));
    this.publicadorService.publicarDonacionEntregada(entregaId);

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }

  @Override
  public List<EntregaDto> obtenerEntregasPorEstado(TipoEstado tipoEstado) {
    return this.entregasRepository.getEntregas(e -> e.getTipoEstado() == tipoEstado)
        .stream()
        .map(this.entregasMapper::entregaToEntregaDto)
        .toList();
  }

  @Override
  public List<RutaDiariaDto> obtenerRutasDiarias(LocalDate fecha) {
    PuntoDto deposito = new PuntoDto(Deposito.LATITUD, Deposito.LONGITUD);

    return this.entregasRepository.getEntregasDiarias(fecha).stream()
        .filter(ed -> ed != null && ed.getCamion() != null && ed.getCamion().getId() != null)
        .map(ed -> toRutaDiariaDto(ed, deposito))
        .toList();
  }

  @Override
  public List<RutaChoferDto> obtenerRutasChofer() {
    List<EntregaDiaria> rutas = this.entregasRepository.getEntregasDiarias(LocalDate.now());
    if (rutas == null || rutas.isEmpty()) {
      rutas = this.entregasRepository.getEntregasDiarias();
    }
    if (rutas == null) {
      return List.of();
    }

    return rutas.stream()
        .filter(ed -> ed != null && ed.getCamion() != null && ed.getCamion().getId() != null)
        .sorted(Comparator.comparing(
            EntregaDiaria::getFechaEntrega,
            Comparator.nullsLast(Comparator.reverseOrder())))
        .map(this::toRutaChoferDto)
        .toList();
  }

  private RutaDiariaDto toRutaDiariaDto(EntregaDiaria entregaDiaria, PuntoDto deposito) {
    List<ParadaRutaDto> paradas = entregaDiaria.getParadas().stream()
        .filter(p -> p != null && p.getEntrega() != null)
        .sorted(Comparator.comparingInt(Parada::getNumero))
        .map(p -> new ParadaRutaDto(
            p.getNumero(),
            p.getEntrega().getDestino(),
            p.getEntrega().getLatitud(),
            p.getEntrega().getLongitud()
        ))
        .toList();

    return new RutaDiariaDto(
        entregaDiaria.getCamion().getId().toHexString(),
        entregaDiaria.getCamion().getPatente(),
        deposito,
        paradas
    );
  }

  private RutaChoferDto toRutaChoferDto(EntregaDiaria entregaDiaria) {
    List<ParadaChoferDto> paradas = entregaDiaria.getParadas().stream()
        .filter(p -> p != null && p.getEntrega() != null)
        .sorted(Comparator.comparingInt(Parada::getNumero))
        .map(this::toParadaChoferDto)
        .toList();

    boolean tienePendientes = paradas.stream()
        .anyMatch(p -> TipoEstado.PENDIENTE.name().equals(p.estado()));

    String entregaDiariaId = entregaDiaria.getId() != null
        ? entregaDiaria.getId().toHexString()
        : "";

    return new RutaChoferDto(
        entregaDiariaId,
        entregaDiaria.getCamion().getId().toHexString(),
        entregaDiaria.getCamion().getPatente(),
        entregaDiaria.getFechaEntrega(),
        entregaDiaria.getDuracion(),
        (int) Math.round(entregaDiaria.getDistancia()),
        tienePendientes,
        paradas
    );
  }

  private ParadaChoferDto toParadaChoferDto(Parada parada) {
    Entrega entrega = parada.getEntrega();
    String estado = entrega.getTipoEstado() != null
        ? entrega.getTipoEstado().name()
        : TipoEstado.PENDIENTE.name();
    List<String> bienes = entrega.getBienes().stream()
        .map(this::formatearBien)
        .toList();

    return new ParadaChoferDto(
        parada.getNumero(),
        entrega.getId(),
        entrega.getCodigo(),
        entrega.getDestino(),
        entrega.getLatitud(),
        entrega.getLongitud(),
        estado,
        entrega.getMotivoFalla(),
        bienes
    );
  }

  private String formatearBien(Bien bien) {
    String magnitud = bien.getMagnitud() != null && !bien.getMagnitud().isBlank()
        ? " " + bien.getMagnitud()
        : "";
    String descripcion = bien.getDescripcion() != null ? bien.getDescripcion() : "";
    return bien.getCantidad() + magnitud + " - " + descripcion;
  }

  @Override
  public EntregaDto registrarFalla(Long entregaId, String motivo) {
    if (motivo == null || motivo.isBlank()) {
      throw new IllegalArgumentException("El motivo de la entrega fallida es obligatorio");
    }

    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");
    }

    String motivoLimpio = motivo.trim();
    entrega.pasarSiguienteEstado(TipoEstado.NO_RECIBIDA);
    entrega.setMotivoFalla(motivoLimpio);

    this.entregasRepository.guardarEntrega(entrega);

    this.eventPublisher.publishEvent(new EntregaFallidaEvent(entregaId, motivoLimpio));
    this.publicadorService.publicarDonacionFallida(entregaId, motivoLimpio);

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }

  @Override
  public EntregaDto regresarDeposito(Long entregaId) {
    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");
    }

    entrega.pasarSiguienteEstado(TipoEstado.PENDIENTE);
    entrega.setMotivoFalla(null);

    this.entregasRepository.guardarEntrega(entrega);

    this.publicadorService.publicarDonacionEnDeposito(entregaId);

    return this.entregasMapper.entregaToEntregaDto(entrega);
  }
}
