package com.donatrack.servicioincentivos.repositories.implem;

import com.donatrack.servicioincentivos.domain.mision.Completitud;
import com.donatrack.servicioincentivos.domain.mision.DonacionesExitosas;
import com.donatrack.servicioincentivos.domain.mision.HabilDonador;
import com.donatrack.servicioincentivos.domain.mision.Insignia;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.mision.Racha;
import com.donatrack.servicioincentivos.repositories.MisionRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
public class MisionesRepositoryImplem implements MisionRepository {

  private static final Long idMision = 0L;

  private  static final List<Mision> MisionesColaborador = new ArrayList<>(
      List.of(
        new Racha( idMision , "racha 1", "bien venido" , new Insignia(null, "primerizo", "primera don", "first"),1),
        new HabilDonador(idMision, "habil 1 ", "fuste habil", new Insignia(null, "donate habil", "dono habilmente", "donatehabil"),3),
          new DonacionesExitosas(idMision, "don exitosas", "bien donado", new Insignia(null, "don exitoso", "don exitosamente", "donexitoso"),5),
          new Completitud(idMision, "completitud", "bien completado", new Insignia(null, "completitud", "completado", "completitud"),10)
      )
  );
  private  static final List<Mision> MisionesSostenedor = new ArrayList<>(
      List.of(
          new Racha( idMision , "racha 10", "nueva categoria nuevo vos" , new Insignia(null, "mundo mejor", "el colaborador", "first colab"),10),
          new HabilDonador(idMision, "habil 11 ", "fuste crack habil", new Insignia(null, "donate habil", "dono habilmente", "pulpo"),11),
          new DonacionesExitosas(idMision, "colaborador exitoso", "este sabe", new Insignia(null, "los diste todo la rompiste", "don muy exitosamente", "donexitoso"),10),
          new Completitud(idMision, "etasmos llenos", "cuantas cosas", new Insignia(null, "bingooo", "completado", "completitud"),20)
      )
  );

  private  static final List<Mision> MisionesTrasformador = new ArrayList<>(
      List.of(
          new Racha( idMision , "racha 24", "rachaaaaa" , new Insignia(null, "poco tiktok", "seguis aqui", "donador"),24),
          new HabilDonador(idMision, "habil 40 ", "queque", new Insignia(null, "muchos bines", "spiderman de las donaciones", "doante spiderman"),30),
          new DonacionesExitosas(idMision, "todo donacion", "dono un monton", new Insignia(null, "Deus", "god", "ra"),30),
          new Completitud(idMision, "como histe?", "bien donadossss", new Insignia(null, "tenes de todo", "quedan categorias", "oaaaaa"),35)
      )
  );


  @Override
  public Mision getMisionColaborador(Long id) {
    return MisionesColaborador.stream()
        .filter(d -> Objects.equals(d.getId(), id))
        .findFirst()
        .orElse(null);
  }
  @Override
  public Mision getMisionSostenedor(Long id) {
    return MisionesSostenedor.stream()
        .filter(d -> Objects.equals(d.getId(), id))
        .findFirst()
        .orElse(null);
  }
  @Override
  public Mision getMisionTrasformador(Long id) {
    return MisionesTrasformador.stream()
        .filter(d -> Objects.equals(d.getId(), id))
        .findFirst()
        .orElse(null);
  }

  @Override
  public List<Mision> getMisionesColaborador() {
    return new ArrayList<>(MisionesColaborador);
  }
  @Override
  public List<Mision> getMisionesSostenedor() {
    return new ArrayList<>(MisionesSostenedor);
  }
  @Override
  public  List<Mision> getMisionesTrasformador() {
    return new ArrayList<>(MisionesTrasformador);
  }
}
