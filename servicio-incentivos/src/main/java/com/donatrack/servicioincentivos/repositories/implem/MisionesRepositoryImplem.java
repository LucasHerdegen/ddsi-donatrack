package com.donatrack.servicioincentivos.repositories.implem;

import com.donatrack.servicioincentivos.domain.donante.CategoriaMisiones;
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

  private  static final CategoriaMisiones MisionesColaborador = new CategoriaMisiones("Colaborador", new ArrayList<>(
      /*TODO
      List.of(
          new Racha( idMision , "racha 1", "bien venido" , new Insignia(null, "primerizo", "primera don", "first"),1),
          new HabilDonador(idMision, "habil 1 ", "fuste habil", new Insignia(null, "donate habil", "dono habilmente", "donatehabil"),3),
          new DonacionesExitosas(idMision, "don exitosas", "bien donado", new Insignia(null, "don exitoso", "don exitosamente", "donexitoso"),5),
          new Completitud(idMision, "completitud", "bien completado", new Insignia(null, "completitud", "completado", "completitud"),10)
      )
      */
  ));
  private  static final CategoriaMisiones MisionesSostenedor = new CategoriaMisiones ( "Sostenedor",new ArrayList<>(
      /*
      List.of(
          new Racha( idMision , "racha 10", "nueva categoria nuevo vos" , new Insignia(null, "mundo mejor", "el colaborador", "first colab"),10),
          new HabilDonador(idMision, "habil 11 ", "fuste crack habil", new Insignia(null, "donate habil", "dono habilmente", "pulpo"),11),
          new DonacionesExitosas(idMision, "colaborador exitoso", "este sabe", new Insignia(null, "los diste todo la rompiste", "don muy exitosamente", "donexitoso"),10),
          new Completitud(idMision, "etasmos llenos", "cuantas cosas", new Insignia(null, "bingooo", "completado", "completitud"),20)
      )
      */
  ));

  private  static final CategoriaMisiones MisionesTrasformador =new CategoriaMisiones ( "Trasformador",new ArrayList<>(
      /*
      List.of(
          new Racha( idMision , "racha 24", "rachaaaaa" , new Insignia(null, "poco tiktok", "seguis aqui", "donador"),24),
          new HabilDonador(idMision, "habil 40 ", "queque", new Insignia(null, "muchos bines", "spiderman de las donaciones", "doante spiderman"),30),
          new DonacionesExitosas(idMision, "todo donacion", "dono un monton", new Insignia(null, "Deus", "god", "ra"),30),
          new Completitud(idMision, "como histe?", "bien donadossss", new Insignia(null, "tenes de todo", "quedan categorias", "oaaaaa"),35)
      )
      */
  ));

  private static final List<CategoriaMisiones> listaMisionesPorCategoria = List.of(
      MisionesColaborador,
      MisionesSostenedor,
      MisionesTrasformador
  );
  @Override
  public CategoriaMisiones nuevaCategoria(String nombreDeLaCategoriaVieja){
    for (int i = 0; i < listaMisionesPorCategoria.size(); i++) {
      if (listaMisionesPorCategoria.get(i).getCategoria().equals(nombreDeLaCategoriaVieja)) {
        if (i + 1 < listaMisionesPorCategoria.size()) {
          CategoriaMisiones next = listaMisionesPorCategoria.get(i + 1);
          return new CategoriaMisiones(next.getCategoria(), new ArrayList<>(next.getMisiones()));
        }
        return null;
      }
    }
    return null;
  }

}
