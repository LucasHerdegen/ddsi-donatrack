package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.Mision;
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
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.MisionJpaRepository;
import com.donatrack.servicioincentivos.repositories.categoriaDonateJpaRepository;
import com.donatrack.servicioincentivos.services.DonanteService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DonanteServiceImplem implements DonanteService {

  private final categoriaDonateJpaRepository categoriaDonateJpaRepository;
  private final DonanteRepository donanteRepository;
  private final MisionJpaRepository misionJpaRepository;

  private static final int LARGO_MAXIMO_NOMBRE = 50;

  @Override
  @Transactional
  public void registrarDonante(UsuarioRegistradoEvento evento) {
    if (evento == null || !"DONANTE".equalsIgnoreCase(evento.rol()) || donanteRepository.existe(evento.id())) {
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
    CategoriaDonante categoriaInicial = categoriaDonateJpaRepository.findAllByActivaTrueOrderByOrdenAsc().stream()
        .findFirst()
        .orElse(null);
    Mision primeraMision = categoriaInicial == null ? null
        : misionJpaRepository.findPrimerasDeCategoria(categoriaInicial.getIdCat()).stream()
            .findFirst()
            .orElse(null);

    donanteRepository.guardar(new Donante(id, truncarNombre(nombre), categoriaInicial, primeraMision));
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

    donante.actualizarVisibilidadInsignias(request.visible());
    donanteRepository.guardar(donante);
  }

  @Override
  @Transactional(readOnly = true)
  public List<DonanteParaRankingResponse> getDonantesParaRanking(int anio, int mes) {
    return donanteRepository.getAllDonantes().stream()
        .map(d -> new DonanteParaRankingResponse(d.getId(), d.getNombre(), d.cantidadMisionesCompletadasEn(anio, mes)))
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<CategoriaDonanteResponse> getCategoria(Long id) {
    var donante = donanteRepository.getDonante(id);
    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    List<CategoriaDonante> categorias = categoriaDonateJpaRepository.findAllByActivaTrueOrderByOrdenAsc();
    if (categorias == null || categorias.isEmpty()) {
      throw new CategoriasNotFoundException();
    }

    CategoriaDonante categoriaActual = donante.getCategoria();

    return categorias.stream()
        .map(c -> new CategoriaDonanteResponse(
            c.getNombre(),
            categoriaActual != null && (categoriaActual.getIdCat() == c.getIdCat()
                || (categoriaActual.getNombre() != null && categoriaActual.getNombre().equalsIgnoreCase(c.getNombre())))
        ))
        .toList();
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
    CategoriaDonante nueva = new CategoriaDonante(nombre, ordenFinal);
    return categoriaDonateJpaRepository.save(nueva);
  }

  @Override
  @Transactional(readOnly = true)
  public MetricasDonanteResponse getMetricas(Long id) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    List<DonacionResponse> historial = donante.getHistorialDonaciones().stream()
        .map(this::aDonacionResponse)
        .toList();

    long totalOrganizaciones = historial.stream()
        .map(DonacionResponse::entidadBeneficiariaId)
        .filter(Objects::nonNull)
        .distinct()
        .count();

    int anioActual = LocalDate.now().getYear();
    int mesActual = LocalDate.now().getMonthValue();
    int misionesPropias = donante.cantidadMisionesCompletadasEn(anioActual, mesActual);
    int posicion = misionesPropias == 0
        ? 0
        : (int) donanteRepository.contarDonantesConMasMisionesEnMes(
            anioActual, mesActual, misionesPropias) + 1;

    Map<String, Long> donacionesPorPeriodo = historial.stream()
        .collect(Collectors.groupingBy(
            d -> YearMonth.from(d.fecha()).toString(),
            TreeMap::new,
            Collectors.counting()));

    return new MetricasDonanteResponse(historial.size(), totalOrganizaciones, posicion, donacionesPorPeriodo);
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
        d.getEstado().name(),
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
    InsigniaResponse insignea = new InsigniaResponse(misionActual.getInsignia().getNombre(),
        misionActual.getInsignia().getDescripcion(),
        misionActual.getInsignia().getFoto());

    return new MisionResponse(
        misionActual.getNombre(),
        misionActual.getDescripcion(),
        misionActual.estadoActual(donante),
        misionActual.getCantidadTotal(),
        insignea);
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
            i.getFoto()))
        .toList();
  }

}
