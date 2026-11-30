package com.donatrack.serviciologistica.repositories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.repositories.implem.CoordenadaRepositoryImplem;
import dev.morphia.Datastore;
import dev.morphia.aggregation.Aggregation;
import dev.morphia.aggregation.stages.Group;
import dev.morphia.aggregation.stages.Sort;
import dev.morphia.query.internal.MorphiaCursor;
import java.time.LocalDateTime;
import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CoordenadaRepositoryImplemTest {

  @Test
  @DisplayName("getUltimasCoordenadas proyecta camionId, latitud, longitud y timestamp en Group")
  @SuppressWarnings("unchecked")
  void getUltimasCoordenadas_ProyectaCamposEnGroup() {
    Datastore datastore = mock(Datastore.class);
    Aggregation<Coordenada> aggregation = mock(Aggregation.class);
    MorphiaCursor<Coordenada> cursor = mock(MorphiaCursor.class);

    ObjectId camionId = new ObjectId("6520a0000000000000000001");
    Coordenada coord = new Coordenada(camionId, -34.6037, -58.3845);
    coord.setTimestamp(LocalDateTime.of(2026, 11, 23, 15, 0));

    when(datastore.aggregate(Coordenada.class)).thenReturn(aggregation);
    when(aggregation.sort(any(Sort.class))).thenReturn(aggregation);
    when(aggregation.group(any(Group.class))).thenReturn(aggregation);
    when(aggregation.execute(eq(Coordenada.class))).thenReturn(cursor);
    when(cursor.hasNext()).thenReturn(true, false);
    when(cursor.next()).thenReturn(coord);

    CoordenadaRepositoryImplem repo = new CoordenadaRepositoryImplem(datastore);
    List<Coordenada> resultado = repo.getUltimasCoordenadas();

    assertThat(resultado).hasSize(1);
    assertThat(resultado.get(0).getCamionId()).isEqualTo(camionId);

    ArgumentCaptor<Group> groupCaptor = ArgumentCaptor.forClass(Group.class);
    verify(aggregation).group(groupCaptor.capture());
    assertThat(groupCaptor.getValue().getFields().getFields())
        .extracting("name")
        .containsExactlyInAnyOrder("camionId", "latitud", "longitud", "timestamp");
  }
}
