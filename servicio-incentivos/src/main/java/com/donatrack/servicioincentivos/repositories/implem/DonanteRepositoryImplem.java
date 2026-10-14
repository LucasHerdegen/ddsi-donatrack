package com.donatrack.servicioincentivos.repositories.implem;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.HabilDonador;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.mision.Racha;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.MisionJpaRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import com.donatrack.servicioincentivos.repositories.categoriaDonateJpaRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;


@Repository
@RequiredArgsConstructor
public class DonanteRepositoryImplem implements DonanteRepository {
  private final List<Donante> donantes = new ArrayList<>();
  private final Map<Long, Mision> misiones = new HashMap<>();
  private Long idGlobal = 0L;

  @PostConstruct
  public void initData(){
    Insignia insigniaColaborador = new Insignia(null, "mundo mejor", "el colaborador", "first colab", null);
    Insignia insigniaSostenedor = new Insignia(null, "Pilar Solidario", "Insignia nivel Sostenedor", "https://api.dicebear.com/7.x/icons/svg?icon=award&backgroundColor=3b82f6", null);

    CategoriaDonante categoriaColaborador = new CategoriaDonante("Colaborador", 1);
    categoriaColaborador.setIdCat(1L);

    CategoriaDonante categoriaSostenedor = new CategoriaDonante("Sostenedor", 2);
    categoriaSostenedor.setIdCat(2L);

    CategoriaDonante categoriaTransformador = new CategoriaDonante("Transformador", 3);
    categoriaTransformador.setIdCat(3L);

    // Misión siguiente (Categoría Sostenedor)
    Mision misionSostenedor = new Mision(
        10L,
        "Aporte Sostenedor",
        "Realiza una donación de 2 o más artículos para afianzarte en tu categoría Sostenedor",
        insigniaSostenedor,
        2,
        new HabilDonador(),
        null,
        categoriaSostenedor
    );

    // Misión actual de Laura Gómez (Categoría Colaborador, transiciona a la 10L)
    Mision misionFrancisco = new Mision(
        4L,
        "habil 1",
        "nueva categoria nuevo vos",
        insigniaColaborador,
        1,
        new HabilDonador(),
        10L,
        categoriaColaborador
    );

    Mision misionLautaro = new Mision(3L, "racha 10", "nueva categoria nuevo vos", insigniaColaborador, 10, new Racha(), null, categoriaColaborador);
    Mision misionTransformador = new Mision(5L, "racha 24", "rachaaaaa", insigniaColaborador, 24, new Racha(), null, categoriaTransformador);

    misiones.put(3L, misionLautaro);
    misiones.put(4L, misionFrancisco);
    misiones.put(5L, misionTransformador);
    misiones.put(10L, misionSostenedor);

    donantes.add(new Donante(idGlobal++, "Lautaro Narizzano",
        new CategoriaDonante("Colaborador", misionLautaro, 1),
        List.of(), LocalDate.now()));
    donantes.add(new Donante(idGlobal++, "Francisco Garcia",
        new CategoriaDonante("Colaborador", misionFrancisco, 1),
        List.of(), LocalDate.now()));
    donantes.add(new Donante(idGlobal++, "jefrey",
        new CategoriaDonante("Transformador", misionTransformador, 2),
        List.of(), LocalDate.now()));
    donantes.add(new Donante(idGlobal++, "Laura Gómez",
        new CategoriaDonante("Colaborador", misionFrancisco, 1),
        List.of(), LocalDate.now()));
    donantes.add(new Donante(idGlobal++, "adolfo",
        new CategoriaDonante("Transformador", misionTransformador, 2),
        List.of(), LocalDate.now()));

    Donante lautaro = donantes.getFirst();
    lautaro.nuevaDonacion(new Donacion(1L, 10L, "Alimentos", EstadoDonacion.ENTREGADA, LocalDate.of(2025, 1, 10), 50));
    lautaro.nuevaDonacion(new Donacion(2L, 11L, "Mobiliario", EstadoDonacion.ENTREGADA, LocalDate.of(2025, 1, 25), 6));
    lautaro.nuevaDonacion(new Donacion(3L, 12L, "Alimentos", EstadoDonacion.ENTREGADA, LocalDate.of(2025, 2, 14), 30));
    lautaro.nuevaDonacion(new Donacion(4L, 13L, "Vestimenta", EstadoDonacion.ENTREGADA, LocalDate.of(2025, 3, 5), 20));
    lautaro.nuevaDonacion(new Donacion(5L, null, "Alimentos", EstadoDonacion.EN_DEPOSITO, LocalDate.of(2025, 3, 20), 40));

    lautaro.completarMision(misionTransformador);
    lautaro.completarMision(misionTransformador);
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

  @Override
  public Mision getMision(Long id) {
    return misiones.get(id);
  }
}
