package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.inbox.RutaInbox;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;

public interface RutaInboxRepository {

  void guardar(RutaInbox inbox);

  Optional<RutaInbox> buscarPorRequestId(String requestId);

  boolean existePorRequestId(String requestId);

  List<RutaInbox> buscarPendientes(LocalDateTime antesDe, int limite);

  RutaInbox bloquearParaProcesar(ObjectId id);

  void actualizar(RutaInbox inbox);

  void purgarProcesadosAnterioresA(LocalDateTime limite);
}
