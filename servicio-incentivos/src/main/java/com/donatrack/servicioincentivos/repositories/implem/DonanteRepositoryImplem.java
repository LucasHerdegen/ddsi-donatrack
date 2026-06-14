package com.donatrack.servicioincentivos.repositories.implem;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.DonacionesExitosas;
import com.donatrack.servicioincentivos.domain.mision.HabilDonador;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.mision.Racha;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Repository;


@Repository

public class DonanteRepositoryImplem implements DonanteRepository {
  private final List<Donante> donantes = new ArrayList<>();
  private Long idGlobal = 0L;

  @PostConstruct
  public void initData(){
    donantes.add(new Donante(idGlobal++, "Lautaro Narizzano", new CategoriaDonante("Colaborador", List.of(
              new Racha(3L, "racha 10", "nueva categoria nuevo vos", new Insignia("mundo mejor", "el colaborador", "first colab"), 10)), new MisionesRepositoryImplem())));
    donantes.add(new Donante(idGlobal++, "Francisco Garcia", new CategoriaDonante("Transformador", List.of(
            new HabilDonador(4L, "racha 10", "nueva categoria nuevo vos", new Insignia("mundo mejor", "el colaborador", "first colab"), 1)), new MisionesRepositoryImplem())));
    donantes.add(new Donante(idGlobal++, "jefrey", new CategoriaDonante("Transformador", List.of(), new MisionesRepositoryImplem())));
    donantes.add(new Donante(idGlobal++, "carlos", new CategoriaDonante("Transformador", List.of(), new MisionesRepositoryImplem())));
    donantes.add(new Donante(idGlobal++, "adolfo", new CategoriaDonante("Transformador", List.of(), new MisionesRepositoryImplem())));

    Donante lautaro = donantes.get(0);
    lautaro.nuevaDonacion(new Donacion(1L, 10L, "Alimentos", EstadoDonacion.ENTREGADA, LocalDate.of(2025, 1, 10), 50));
    lautaro.nuevaDonacion(new Donacion(2L, 11L, "Mobiliario", EstadoDonacion.ENTREGADA, LocalDate.of(2025, 1, 25), 6));
    lautaro.nuevaDonacion(new Donacion(3L, 12L, "Alimentos", EstadoDonacion.ENTREGADA, LocalDate.of(2025, 2, 14), 30));
    lautaro.nuevaDonacion(new Donacion(4L, 13L, "Vestimenta", EstadoDonacion.ENTREGADA, LocalDate.of(2025, 3, 5), 20));
    lautaro.nuevaDonacion(new Donacion(5L, null, "Alimentos", EstadoDonacion.EN_DEPOSITO, LocalDate.of(2025, 3, 20), 40));

    Insignia insigniaTest = new Insignia("Donador Activo", "Completo donaciones exitosas", "foto.png");
    DonacionesExitosas mision1 = new DonacionesExitosas(1L, "Mision 1", "Descripcion 1", insigniaTest, 5);
    DonacionesExitosas mision2 = new DonacionesExitosas(2L, "Mision 2", "Descripcion 2", insigniaTest, 10);
    lautaro.completarMision(mision1);
    mision1.setFechaFinalizacion(LocalDate.of(2026, 5, 10));
    lautaro.completarMision(mision2);
    mision2.setFechaFinalizacion(LocalDate.of(2026, 5, 20));

    /*Donante francisco = donantes.get(1);
    DonacionesExitosas mision3 = new DonacionesExitosas(3L, "Mision 3", "Descripcion 3", insigniaTest, 5);
    francisco.completarMision(mision3);
    mision3.setFechaFinalizacion(LocalDate.of(2026, 5, 15));*/
  }

  @Override
  public Donante getDonante(Long id) {
    return donantes.stream()
        .filter(d -> Objects.equals(d.getId(), id))
        .findFirst()
        .orElse(null);
  }

  @Override
  public List<Donante> getAllDonantes() {
    return List.copyOf(donantes);
  }
}
