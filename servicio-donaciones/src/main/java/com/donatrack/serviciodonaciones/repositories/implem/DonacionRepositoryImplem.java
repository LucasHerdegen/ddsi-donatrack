package com.donatrack.serviciodonaciones.repositories.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.repositories.DonacionRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class DonacionRepositoryImplem implements DonacionRepository
{
  private static final List<DonacionEntrante> donaciones = new ArrayList<>(
      Arrays.asList(
          new DonacionEntrante(Donante.builder().id(51423L).nombre("Lucas").documento(1212L).tipoDonante(TipoDonante.PERSONA).build(), "Borren a Cristina", new ArrayList<>(), 1L),
          new DonacionEntrante(Donante.builder().id(51424L).nombre("Tu vieja").documento(6767L).tipoDonante(TipoDonante.PERSONA).build(), "Borren a Cristina x2", new ArrayList<>(), 2L),
          new DonacionEntrante(Donante.builder().id(51425L).nombre("B Nacional").documento(2011L).tipoDonante(TipoDonante.PERSONA).build(), "Borren a Cristina x3", new ArrayList<>(), 3L)
      )
  );

  private static final List<DonacionSegmentada> donacionesSegmentadas = new ArrayList<>();

  private static final AtomicLong globalId = new AtomicLong(4L);

  @Override
  public DonacionEntrante getDonacion(Long id)
  {
    return donaciones.stream().filter(d -> Objects.equals(d.getId(), id)).findFirst().orElse(null);
  }

  @Override
  public List<DonacionEntrante> getDonaciones()
  {
    return Collections.unmodifiableList(donaciones);
  }

  @Override
  public DonacionSegmentada getDonacionSegmentada(Long id)
  {
    return donacionesSegmentadas.stream().filter(d -> Objects.equals(d.getId(), id)).findFirst().orElse((null));
  }

  @Override
  public DonacionEntrante createDonacion(DonacionEntrante donacionEntrante)
  {
    donacionEntrante.setId(globalId.getAndIncrement());
    donaciones.add(donacionEntrante);
    return donacionEntrante;
  }

  @Override
  public void createDonacionSegmentada(List<DonacionSegmentada> donacionesSeg)
  {
    donacionesSeg.forEach(d -> d.setId(globalId.getAndIncrement()));
    donacionesSegmentadas.addAll(donacionesSeg);
  }

  @Override
  public List<DonacionSegmentada> getDonacionesSegmentadas()
  {
    return Collections.unmodifiableList(donacionesSegmentadas);
  }

  @Override
  public List<DonacionSegmentada> getDonacionesByEstado(String estadoDonacion)
  {
    return donacionesSegmentadas.stream()
        .filter(d -> d.getTipoEstado() != null && Objects.equals(d.getTipoEstado().name(), estadoDonacion))
        .toList();
  }

  @Override
  public List<DonacionSegmentada> getDonacionesByDonanteId(Long donanteId)
  {
    return donaciones.stream()
        .filter(de -> de.getDonante() != null && Objects.equals(de.getDonante().getId(), donanteId))
        .flatMap(de -> de.getDonacionesSegmentadas().stream())
        .toList();
  }

  @Override
  public DonacionEntrante deleteDonacionEntrante(Long id)
  {
    var donacion = this.getDonacion(id);
    donaciones.remove(donacion);

    return donacion;
  }

  @Override
  public void deleteDonacionSegmentada(Long id)
  {
    var donacion = this.getDonacionSegmentada(id);
    donacionesSegmentadas.remove(donacion);
  }

  @Override
  public int contarDonacionesUltimoTrimestre(Long entidadId)
  {
    java.time.LocalDate hace3Meses = java.time.LocalDate.now().minusMonths(3);

    return (int) donacionesSegmentadas.stream()
        .filter(d -> d.getEntidadBeneficiaria() != null)
        .filter(d -> Objects.equals(d.getEntidadBeneficiaria().getId(), entidadId))
        .filter(d -> d.getFechaIngreso() != null && !d.getFechaIngreso().isBefore(hace3Meses))
        .count();
  }
}
