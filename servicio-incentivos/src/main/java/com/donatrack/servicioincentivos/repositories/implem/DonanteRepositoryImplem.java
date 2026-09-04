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
import java.io.Console;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;


@Repository

public class DonanteRepositoryImplem implements DonanteRepository {
  private final List<Donante> donantes = new ArrayList<>();
  private Long idGlobal = 0L;

  @PostConstruct
  public void initData(){
    Insignia insigniaColaborador = new Insignia(null, "mundo mejor", "el colaborador", "first colab");

    Mision misionLautaro = new Mision(3L, "racha 10", "nueva categoria nuevo vos", insigniaColaborador, null, 10, new Racha(), null);
    Mision misionFrancisco = new Mision(4L, "habil 1", "nueva categoria nuevo vos", insigniaColaborador, null, 1, new HabilDonador(), null);
    Mision misionTransformador = new Mision(5L, "racha 24", "rachaaaaa", insigniaColaborador, null, 24, new Racha(), null);

    donantes.add(new Donante(idGlobal++, "Lautaro Narizzano",
        new CategoriaDonante("Colaborador", misionLautaro,1 ),
        List.of(), LocalDate.now()));
    donantes.add(new Donante(idGlobal++, "Francisco Garcia",
        new CategoriaDonante("Colaborador", misionFrancisco,1 ),
        List.of(), LocalDate.now()));
    donantes.add(new Donante(idGlobal++, "jefrey",
        new CategoriaDonante("Transformador", misionTransformador, 2),
        List.of(), LocalDate.now()));
    donantes.add(new Donante(idGlobal++, "carlos",
        new CategoriaDonante("Transformador", misionTransformador, 2),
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

    //Insignia insigniaTest = new Insignia(null, "Donador Activo", "Completo donaciones exitosas", "foto.png");
    //Mision mision1 = new Mision(1L, "Mision 1", "Descripcion 1", insigniaTest, null, 5, new DonacionesExitosas(), null);
    //Mision mision2 = new Mision(2L, "Mision 2", "Descripcion 2", insigniaTest, null, 10, new DonacionesExitosas(), null);

    lautaro.completarMision();
    //mision1.setFechaFinalizacion(LocalDate.of(2026, 5, 10));
    lautaro.completarMision();
    //mision2.setFechaFinalizacion(LocalDate.of(2026, 5, 20));
    //todo arregalr como se finalizan
  }

  @Override
  public String siguienteCategoria(String categoriaActual){
    //TODO
    //pedirle a la base de datos que me diga el nombre la siguiente categoria
    return "Transformador";
  }

  public Mision proximaMision(CategoriaDonante categoriaDonante){
    //TODO
    String hola=null;
    if(categoriaDonante.getMisionActual().getSigMisionId() == null){
      //agarrar de la categoria donate la mision con id 1
      hola="hola";
      //TODO

    }else{
      //agarrar el numero de
      // categoriaDonante.getMisionActual().getSigMisionId()
      hola="chau";
    }
    System.out.println(hola);//esta ercho para que maven pase
    return null;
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
