package com.donatrack.servicioincentivos.repositories.implem;

import com.donatrack.servicioincentivos.domain.donacion.Categoria;
import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.Colaborador;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Repository;


@Repository
public class DonanteRepositoryImplem implements DonanteRepository {

  private static Long idGlobal = 0L;

  private static final List<Donante> donantes = new ArrayList<>(
      List.of(
          new Donante(idGlobal++, "Lautaro Narizzano", new Colaborador("Colaborador", List.of())),
          new Donante(idGlobal++, "Francisco Garcia", new Colaborador("Transformador", List.of())),
          new Donante(idGlobal++, "jefrey", new Colaborador("Transformador", List.of())),
          new Donante(idGlobal++, "carlos", new Colaborador("Transformador", List.of())),
          new Donante(idGlobal++, "adolfo", new Colaborador("Transformador", List.of()))
      )
  );

  static {
    Donante lautaro = donantes.get(0);
    lautaro.agregarDonacion(new Donacion(1L, "Comedor", new Categoria("Alimentos"), EstadoDonacion.ENTREGADA, LocalDate.of(2025, 1, 10), 50));
    lautaro.agregarDonacion(new Donacion(2L, "Escuela", new Categoria("Mobiliario"), EstadoDonacion.ENTREGADA, LocalDate.of(2025, 1, 25), 6));
    lautaro.agregarDonacion(new Donacion(3L, "UTN", new Categoria("Alimentos"), EstadoDonacion.ENTREGADA, LocalDate.of(2025, 2, 14), 30));
    lautaro.agregarDonacion(new Donacion(4L, "Ayuda", new Categoria("Vestimenta"), EstadoDonacion.ENTREGADA, LocalDate.of(2025, 3, 5), 20));
    lautaro.agregarDonacion(new Donacion(5L, "No puedo mas", new Categoria("Alimentos"), EstadoDonacion.EN_DEPOSITO, LocalDate.of(2025, 3, 20), 40));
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
