package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.domain.ranking.RankingItem;
import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.dto.DonanteParaRankingResponse;
import com.donatrack.servicioincentivos.dto.InsigniaResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import com.donatrack.servicioincentivos.dto.MetricasDonanteResponse;
import com.donatrack.servicioincentivos.dto.MisionResponse;
import com.donatrack.servicioincentivos.dto.UsuarioRegistradoEvento;
import com.donatrack.servicioincentivos.exceptions.CategoriasNotFoundException;
import com.donatrack.servicioincentivos.exceptions.DonanteNoMissionExeption;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.exceptions.PeriodoRankingInvalidoException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.MisionJpaRepository;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import com.donatrack.servicioincentivos.repositories.categoriaDonateJpaRepository;
import com.donatrack.servicioincentivos.services.DonanteService;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DonanteServiceImplem implements DonanteService {

  private static final int LARGO_MAXIMO_NOMBRE = 50;
  private static final int VENTANA_MESES_GRAFICO = 11;

  private final categoriaDonateJpaRepository categoriaDonateJpaRepository;
  private final DonanteRepository donanteRepository;
  private final MisionJpaRepository misionJpaRepository;
  private final RankingRepository rankingRepository;

  @Override
  @Transactional
  public void registrarDonante(UsuarioRegistradoEvento evento) {
    if (evento == null
        || !"DONANTE".equalsIgnoreCase(evento.rol())
        || donanteRepository.existe(evento.id())) {
      return;
    }

    crearDonanteConNombre(evento.id(), nombreDesdeEmail(evento));
  }

  @Override
  @Transactional
  public void actualizarNombreDonante(Long id, String nombre) {
    if (id == null || nombre == null || nombre.isBlank()) {
      return;
    }
    String nombreNormalizado = truncarNombre(nombre.trim());
    Donante existente = donanteRepository.getDonante(id);
    if (existente != null) {
      existente.actualizarNombre(nombreNormalizado);
      donanteRepository.guardar(existente);
      return;
    }
    crearDonanteConNombre(id, nombreNormalizado);
  }

  private void crearDonanteConNombre(Long id, String nombre) {
    CategoriaDonante categoriaInicial =
        categoriaDonateJpaRepository.findAllByActivaTrueOrderByOrdenAsc().stream()
            .findFirst()
            .orElse(null);
    Mision primeraMision = categoriaInicial == null
        ? null
        : misionJpaRepository.findPrimerasDeCategoria(categoriaInicial.getIdCat()).stream()
            .findFirst()
            .orElse(null);

    donanteRepository.guardar(
        new Donante(id, truncarNombre(nombre), categoriaInicial, primeraMision));
  }

  private String nombreDesdeEmail(UsuarioRegistradoEvento evento) {
    String email = evento.email() != null ? evento.email() : "donante-" + evento.id();
    String nombre = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
    return truncarNombre(nombre);
  }

  private String truncarNombre(String nombre) {
    return nombre.length() > LARGO_MAXIMO_NOMBRE
        ? nombre.substring(0, LARGO_MAXIMO_NOMBRE)
        : nombre;
  }

  @Override
  @Transactional
  public void actualizarVisibilidadInsignias(Long id, InsigniaVisibilidadRequest request) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    donante.actualizarVisibilidadInsignias(Boolean.TRUE.equals(request.visible()));
    donanteRepository.guardar(donante);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean getVisibilidadInsignias(Long id) {
    var donante = donanteRepository.getDonante(id);
    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }
    return donante.isInsigniasVisibles();
  }

  @Override
  @Transactional(readOnly = true)
  public List<DonanteParaRankingResponse> getDonantesParaRanking(int anio, int mes) {
    try {
      LocalDate.of(anio, mes, 1);
    } catch (DateTimeException ex) {
      throw new PeriodoRankingInvalidoException(anio, mes, ex);
    }
    return donanteRepository.getAllDonantes().stream()
        .map(d -> new DonanteParaRankingResponse(
            d.getId(), d.getNombre(), d.cantidadMisionesCompletadasEn(anio, mes)))
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<CategoriaDonanteResponse> getCategoria(Long id) {
    var donante = donanteRepository.getDonante(id);
    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    List<CategoriaDonante> categorias =
        categoriaDonateJpaRepository.findAllByActivaTrueOrderByOrdenAsc();
    if (categorias == null || categorias.isEmpty()) {
      throw new CategoriasNotFoundException();
    }

    CategoriaDonante categoriaActual = donante.getCategoria();
    int ordenActual = categoriaActual != null && categoriaActual.getOrden() != null
        ? categoriaActual.getOrden()
        : -1;

    return categorias.stream()
        .map(c -> {
          boolean esActual = esCategoriaActual(categoriaActual, c);
          boolean alcanzada = esActual
              || (ordenActual >= 0 && c.getOrden() != null && c.getOrden() <= ordenActual);
          return new CategoriaDonanteResponse(c.getNombre(), esActual, alcanzada);
        })
        .toList();
  }

  private boolean esCategoriaActual(CategoriaDonante actual, CategoriaDonante candidata) {
    if (actual == null) {
      return false;
    }
    if (actual.getIdCat() > 0 && actual.getIdCat() == candidata.getIdCat()) {
      return true;
    }
    return actual.getNombre() != null
        && actual.getNombre().equalsIgnoreCase(candidata.getNombre());
  }

  @Override
  public CategoriaDonante agregarCategoria(String nombre, Integer orden) {
    int ordenFinal;
    if (orden == null) {
      ordenFinal = categoriaDonateJpaRepository.findSiguienteOrden();
    } else {
      categoriaDonateJpaRepository.desplazarOrdenesDesde(orden);
      ordenFinal = orden;
    }
    CategoriaDonante nueva = new CategoriaDonante(nombre.trim(), ordenFinal);
    return categoriaDonateJpaRepository.save(nueva);
  }

  @Override
  @Transactional(readOnly = true)
  public MetricasDonanteResponse getMetricas(Long id) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    List<Donacion> entregadas = donante.getHistorialDonaciones().stream()
        .filter(d -> d.getEstado() == EstadoDonacion.ENTREGADA)
        .toList();

    long totalOrganizaciones = entregadas.stream()
        .map(Donacion::getEntidadBeneficiariaId)
        .filter(Objects::nonNull)
        .distinct()
        .count();

    int anioActual = LocalDate.now().getYear();
    int mesActual = LocalDate.now().getMonthValue();
    int posicion = calcularPosicionRanking(donante, anioActual, mesActual);

    YearMonth limiteInferior = YearMonth.now().minusMonths(VENTANA_MESES_GRAFICO);
    Map<String, Long> donacionesPorPeriodo = entregadas.stream()
        .filter(d -> d.getFecha() != null)
        .filter(d -> !YearMonth.from(d.getFecha()).isBefore(limiteInferior))
        .collect(Collectors.groupingBy(
            d -> YearMonth.from(d.getFecha()).toString(),
            TreeMap::new,
            Collectors.counting()));

    return new MetricasDonanteResponse(
        entregadas.size(), totalOrganizaciones, posicion, donacionesPorPeriodo);
  }

  private int calcularPosicionRanking(Donante donante, int anioActual, int mesActual) {
    if (rankingRepository != null) {
      Optional<Ranking> rankingGuardado =
          rankingRepository.getRanking(LocalDate.of(anioActual, mesActual, 1));
      if (rankingGuardado.isPresent()) {
        return rankingGuardado.get().getItems().stream()
            .filter(item -> Objects.equals(item.getDonanteId(), donante.getId()))
            .mapToInt(RankingItem::getPosicion)
            .findFirst()
            .orElse(0);
      }
    }

    int misionesPropias = donante.cantidadMisionesCompletadasEn(anioActual, mesActual);
    return misionesPropias == 0
        ? 0
        : (int) donanteRepository.contarDonantesConMasMisionesEnMes(
            anioActual, mesActual, misionesPropias) + 1;
  }

  @Override
  @Transactional(readOnly = true)
  public List<DonacionResponse> getHistorial(Long id) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    return donante.getHistorialDonaciones().stream()
        .map(this::aDonacionResponse)
        .toList();
  }

  private DonacionResponse aDonacionResponse(Donacion d) {
    return new DonacionResponse(
        d.getId(),
        d.getEntidadBeneficiariaId(),
        d.getCategoria(),
        d.getEstado() != null ? d.getEstado().name() : null,
        d.getFecha(),
        d.getCantidadItems());
  }

  @Override
  @Transactional(readOnly = true)
  public MisionResponse getMision(Long id) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }
    Mision misionActual = donante.getMisionActual();
    if (misionActual == null) {
      throw new DonanteNoMissionExeption(id);
    }
    InsigniaResponse insignia = new InsigniaResponse(
        misionActual.getInsignia().getNombre(),
        misionActual.getInsignia().getDescripcion(),
        misionActual.getInsignia().getFoto());

    return new MisionResponse(
        misionActual.getNombre(),
        misionActual.getDescripcion(),
        misionActual.estadoActual(donante),
        misionActual.getCantidadTotal(),
        insignia);
  }

  @Override
  @Transactional(readOnly = true)
  public List<InsigniaResponse> getInsignias(Long id) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    return donante.getInsigniasObtenidas().stream()
        .map(i -> new InsigniaResponse(
            i.getNombre(),
            i.getDescripcion(),
            i.getFoto(),
            i.getFecha(),
            i.getUrlPublicacion()))
        .toList();
  }
}
