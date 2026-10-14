package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.dto.DonanteParaRankingResponse;
import com.donatrack.servicioincentivos.dto.InsigniaResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import com.donatrack.servicioincentivos.dto.MetricasDonanteResponse;
import com.donatrack.servicioincentivos.dto.MisionResponse;
import com.donatrack.servicioincentivos.exceptions.CategoriasNotFoundException;
import com.donatrack.servicioincentivos.exceptions.DonanteNoMissionExeption;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.categoriaDonateJpaRepository;
import com.donatrack.servicioincentivos.services.DonanteService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DonanteServiceImplem implements DonanteService {

  private final categoriaDonateJpaRepository categoriaDonateJpaRepository;
  private final DonanteRepository donanteRepository;

  @Override
  public void actualizarVisibilidadInsignias(Long id, InsigniaVisibilidadRequest request) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    donante.actualizarVisibilidadInsignias(request.visible());
  }

  @Override
  public List<DonanteParaRankingResponse> getDonantesParaRanking(int anio, int mes) {
    return donanteRepository.getAllDonantes().stream()
        .map(d -> new DonanteParaRankingResponse(d.getId(), d.getNombre(), d.cantidadMisionesCompletadasEn(anio, mes)))
        .toList();
  }

  @Override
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
        .distinct()
        .count();

    int anioActual = LocalDate.now().getYear();
    int mesActual = LocalDate.now().getMonthValue();
    int posicion = (int) donanteRepository.getAllDonantes().stream()
        .filter(d -> d.cantidadMisionesCompletadasEn(anioActual, mesActual) > donante
            .cantidadMisionesCompletadasEn(anioActual, mesActual))
        .count() + 1;

    Map<String, Long> donacionesPorPeriodo = historial.stream()
        .collect(Collectors.groupingBy(
            d -> YearMonth.from(d.fecha()).toString(),
            TreeMap::new,
            Collectors.counting()));

    return new MetricasDonanteResponse(historial.size(), totalOrganizaciones, posicion, donacionesPorPeriodo);
  }

  @Override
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
  public MisionResponse getMision(Long id) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }
    if (donante.getCategoria().getMisionActual() == null) {
      throw new DonanteNoMissionExeption(id);
    }
    Mision misionActual = donante.getCategoria().getMisionActual();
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
