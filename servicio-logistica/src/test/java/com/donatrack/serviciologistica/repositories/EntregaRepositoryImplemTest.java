package com.donatrack.serviciologistica.repositories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.repositories.implem.EntregaRepositoryImplem;
import dev.morphia.Datastore;
import dev.morphia.query.Query;
import dev.morphia.query.filters.Filter;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class EntregaRepositoryImplemTest {

  @Test
  @SuppressWarnings("unchecked")
  void getEntregasDiariasFiltraPorRangoDelDia() {
    Datastore datastore = mock(Datastore.class);
    Query<EntregaDiaria> query = mock(Query.class);
    EntregaDiaria diaria = new EntregaDiaria();

    when(datastore.find(EntregaDiaria.class)).thenReturn(query);
    when(query.filter(any(Filter.class), any(Filter.class))).thenReturn(query);
    when(query.stream()).thenReturn(Stream.of(diaria));

    EntregaRepositoryImplem repo = new EntregaRepositoryImplem(datastore);
    LocalDate fecha = LocalDate.of(2026, 11, 3);

    List<EntregaDiaria> resultado = repo.getEntregasDiarias(fecha);

    assertThat(resultado).containsExactly(diaria);

    ArgumentCaptor<Filter> inicioCaptor = ArgumentCaptor.forClass(Filter.class);
    ArgumentCaptor<Filter> finCaptor = ArgumentCaptor.forClass(Filter.class);
    verify(query).filter(inicioCaptor.capture(), finCaptor.capture());

    assertThat(inicioCaptor.getValue().getField()).isEqualTo("fechaEntrega");
    assertThat(inicioCaptor.getValue().getValue()).isEqualTo(fecha);
    assertThat(finCaptor.getValue().getField()).isEqualTo("fechaEntrega");
    assertThat(finCaptor.getValue().getValue()).isEqualTo(fecha.plusDays(1));
  }

  @Test
  @SuppressWarnings("unchecked")
  void getEntregaDiariaByEntregaIdBuscaPorDocumentoEnParadasYEntregas() {
    Datastore datastore = mock(Datastore.class);
    Query<EntregaDiaria> query = mock(Query.class);
    EntregaDiaria diaria = new EntregaDiaria();

    when(datastore.find(eq(EntregaDiaria.class), any(Document.class))).thenReturn(query);
    when(query.first()).thenReturn(diaria);

    EntregaRepositoryImplem repo = new EntregaRepositoryImplem(datastore);
    EntregaDiaria resultado = repo.getEntregaDiariaByEntregaId(11L);

    assertThat(resultado).isSameAs(diaria);
    ArgumentCaptor<Document> docCaptor = ArgumentCaptor.forClass(Document.class);
    verify(datastore).find(eq(EntregaDiaria.class), docCaptor.capture());
    assertThat(docCaptor.getValue().getList("$or", Document.class))
        .containsExactly(
            new Document("paradas.entrega.$id", 11L),
            new Document("entregas._id", 11L));
  }
}
