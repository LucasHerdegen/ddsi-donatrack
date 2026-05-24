package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.donacion.Categoria;
import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.dto.DonanteParaRankingResponse;
import com.donatrack.servicioincentivos.dto.InsigniaResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import com.donatrack.servicioincentivos.dto.MetricasDonanteResponse;
import com.donatrack.servicioincentivos.dto.MisionResponse;
import com.donatrack.servicioincentivos.exceptions.DonanteNoMissionExeption;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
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

  private final DonanteRepository donanteRepository;

  @Override
  public DonacionResponse procesarEventoDonacion(DonacionEventoRequest request) {
    var donante = donanteRepository.getDonante(request.donanteId());

    if (donante == null) {
      throw new DonanteNotFoundException(request.donanteId());
    }

    Donacion donacion = new Donacion(
        request.donacionId(),
        request.entidadBeneficiaria(),
        new Categoria(request.categoriaBienes()),
        EstadoDonacion.valueOf(request.estado()),
        request.fecha(),
        request.cantidadItems()
    );

    donante.nuevaDonacion(donacion);

    return new DonacionResponse(
        donacion.getId(),
        donacion.getEntidadBeneficiaria(),
        donacion.getCategoria().getNombre(),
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

    donante.donacionEntregada(donacionId, request.entidadBeneficiaria());
  }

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
  public CategoriaDonanteResponse getCategoria(Long id) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    return new CategoriaDonanteResponse(donante.getCategoria().getNombre());
  }

  @Override
  public MetricasDonanteResponse getMetricas(Long id) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    List<Donacion> historial = donante.getHistorialDonaciones();

    long totalOrganizaciones = historial.stream()
        .map(Donacion::getEntidadBeneficiaria)
        .distinct()
        .count();

    int anioActual = LocalDate.now().getYear();
    int mesActual = LocalDate.now().getMonthValue();
    int posicion = (int) donanteRepository.getAllDonantes().stream()
        .filter(d -> d.cantidadMisionesCompletadasEn(anioActual, mesActual) > donante.cantidadMisionesCompletadasEn(anioActual, mesActual))
        .count() + 1;

    Map<String, Long> donacionesPorPeriodo = historial.stream()
        .collect(Collectors.groupingBy(
            d -> YearMonth.from(d.getFecha()).toString(),
            TreeMap::new,
            Collectors.counting()
        ));

    return new MetricasDonanteResponse(historial.size(), totalOrganizaciones, posicion, donacionesPorPeriodo);
  }

  @Override
  public List<DonacionResponse> getHistorial(Long id) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    return donante.getHistorialDonaciones().stream()
        .map(d -> new DonacionResponse(
            d.getId(),
            d.getEntidadBeneficiaria(),
            d.getCategoria().getNombre(),
            d.getEstado().name(),
            d.getFecha(),
            d.getCantidadItems()
        ))
        .toList();
  }

  @Override
  public MisionResponse  getMision(Long id){
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }
    if (donante.getCategoria().getMisiones().isEmpty()) {
      throw new DonanteNoMissionExeption(id);
    }
    Mision misionActual = donante.getCategoria().getMisiones().getFirst();
    InsigniaResponse insignea = new InsigniaResponse(misionActual.getInsignia().nombre(),
                        misionActual.getInsignia().descripcion(),
                        misionActual.getInsignia().foto());

    return new MisionResponse(
        misionActual.getNombre(),
        misionActual.getDescripcion(),
        misionActual.estadoActual(donante),
        misionActual.getCantidadTotal(),
        insignea);
  }

  @Override
  public List<InsigniaResponse> getInsignias(Long id){
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }


    return donante.getInsigniasObtenidas().stream()
        .map(i -> new InsigniaResponse(
            i.nombre(),
            i.descripcion(),
            i.foto()
        )).
        toList();
  }
}
