package com.donatrack.serviciologistica.repositories.implem;

import com.donatrack.serviciologistica.domain.inbox.EstadoInbox;
import com.donatrack.serviciologistica.domain.inbox.RutaInbox;
import com.donatrack.serviciologistica.repositories.RutaInboxRepository;
import com.mongodb.client.model.ReturnDocument;
import dev.morphia.Datastore;
import dev.morphia.ModifyOptions;
import dev.morphia.query.FindOptions;
import dev.morphia.query.Sort;
import dev.morphia.query.filters.Filters;
import dev.morphia.query.updates.UpdateOperators;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

@Repository
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class RutaInboxRepositoryImplem implements RutaInboxRepository {

  private final Datastore datastore;

  public RutaInboxRepositoryImplem(Datastore datastore) {
    this.datastore = datastore;
  }

  @Override
  public void guardar(RutaInbox inbox) {
    this.datastore.save(inbox);
  }

  @Override
  public Optional<RutaInbox> buscarPorRequestId(String requestId) {
    if (requestId == null || requestId.isBlank()) {
      return Optional.empty();
    }
    return Optional.ofNullable(
        this.datastore.find(RutaInbox.class)
            .filter(Filters.eq("requestId", requestId.trim()))
            .first()
    );
  }

  @Override
  public boolean existePorRequestId(String requestId) {
    if (requestId == null || requestId.isBlank()) {
      return false;
    }
    return this.datastore.find(RutaInbox.class)
        .filter(Filters.eq("requestId", requestId.trim()))
        .count() > 0;
  }

  @Override
  public List<RutaInbox> buscarPendientes(LocalDateTime antesDe, int limite) {
    FindOptions options = new FindOptions()
        .limit(limite)
        .sort(Sort.ascending("fechaRecepcion"));

    return this.datastore.find(RutaInbox.class, options)
        .filter(
            Filters.eq("estado", EstadoInbox.PENDIENTE),
            Filters.lte("proximoIntento", antesDe)
        )
        .stream()
        .toList();
  }

  @Override
  public RutaInbox bloquearParaProcesar(ObjectId id) {
    if (id == null) {
      return null;
    }
    return this.datastore.find(RutaInbox.class)
        .filter(
            Filters.eq("_id", id),
            Filters.eq("estado", EstadoInbox.PENDIENTE)
        )
        .modify(
            new ModifyOptions().returnDocument(ReturnDocument.AFTER),
            UpdateOperators.set("estado", EstadoInbox.PROCESANDO)
        );
  }

  @Override
  public void actualizar(RutaInbox inbox) {
    this.datastore.save(inbox);
  }

  @Override
  public void purgarProcesadosAnterioresA(LocalDateTime limite) {
    if (limite == null) {
      return;
    }
    this.datastore.find(RutaInbox.class)
        .filter(
            Filters.eq("estado", EstadoInbox.PROCESADO),
            Filters.lt("fechaProcesamiento", limite)
        )
        .delete();
  }
}
