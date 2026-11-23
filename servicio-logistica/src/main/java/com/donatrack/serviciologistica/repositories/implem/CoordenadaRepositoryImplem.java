package com.donatrack.serviciologistica.repositories.implem;

import static dev.morphia.aggregation.expressions.AccumulatorExpressions.first;
import static dev.morphia.aggregation.expressions.Expressions.field;
import static dev.morphia.aggregation.stages.Group.group;
import static dev.morphia.aggregation.stages.Group.id;
import static dev.morphia.aggregation.stages.Sort.sort;

import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.repositories.CoordenadaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.FindOptions;
import dev.morphia.query.MorphiaCursor;
import dev.morphia.query.Sort;
import dev.morphia.query.filters.Filters;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.ArrayList;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class CoordenadaRepositoryImplem implements CoordenadaRepository {
  private final Datastore datastore;

  public CoordenadaRepositoryImplem(Datastore datastore) {
    this.datastore = datastore;
  }

  @Override
  public void guardar(Coordenada coordenada) {
    datastore.save(coordenada);
  }

  @Override
  public Coordenada getUltimaCoordenada(ObjectId camionId) {
    FindOptions findOptions = new FindOptions().sort(Sort.descending("timestamp")).limit(1);

    return datastore.find(Coordenada.class, findOptions)
        .filter(Filters.eq("camionId", camionId))
        .first();
  }

  @Override
  public List<Coordenada> getUltimasCoordenadas() {
    List<Coordenada> coordenadas = new ArrayList<>();

    try (MorphiaCursor<Coordenada> cursor = datastore.aggregate(Coordenada.class)
        .sort(sort().descending("timestamp"))
        .group(group(id("camionId"))
            .field("camionId", first(field("camionId")))
            .field("latitud", first(field("latitud")))
            .field("longitud", first(field("longitud")))
            .field("timestamp", first(field("timestamp"))))
        .execute(Coordenada.class)) {
      while (cursor.hasNext()) {
        coordenadas.add(cursor.next());
      }
    }

    return coordenadas;
  }
}
