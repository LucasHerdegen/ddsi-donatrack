package com.donatrack.serviciodonaciones.repositories.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donantes.Persona;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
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
          new DonacionEntrante(new Persona("Lucas", 1212, 51423L), "Borren a Cristina", new ArrayList<>(), 1L),
          new DonacionEntrante(new Persona("Tu vieja", 6767, 51424L), "Borren a Cristina x2", new ArrayList<>(), 2L),
          new DonacionEntrante(new Persona("B Nacional", 2011, 51425L), "Borren a Cristina x3", new ArrayList<>(), 3L)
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
    return donacionesSegmentadas.stream().filter(d -> Objects.equals(d.getEstado().getNombre(), estadoDonacion))
        .toList();
  }

  @Override
  public DonacionSegmentada confirmarAsignacion(Long id)
  {
    this.getDonacionSegmentada(id).asignar();

    return this.getDonacionSegmentada(id);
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
}
