package com.donatrack.servicionotificaciones.repositories;

import com.donatrack.servicionotificaciones.domain.OutboxNotificacion;
import com.donatrack.servicionotificaciones.domain.OutboxNotificacion.EstadoOutbox;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OutboxNotificacionRepository extends JpaRepository<OutboxNotificacion, Long> {

  @Query(
      value = "SELECT * FROM outbox_notificacion "
          + "WHERE estado = 'PENDIENTE' "
          + "AND proximo_intento <= :ahora "
          + "ORDER BY fecha_creacion ASC "
          + "LIMIT :limite "
          + "FOR UPDATE SKIP LOCKED",
      nativeQuery = true
  )
  List<OutboxNotificacion> obtenerLotePendientesConLock(
      @Param("ahora") LocalDateTime ahora,
      @Param("limite") int limite
  );

  @Modifying
  @Query("DELETE FROM OutboxNotificacion o "
      + "WHERE o.estado = :estado "
      + "AND o.fechaActualizacion < :limite")
  int purgarPorEstadoYFechaAnterior(
      @Param("estado") EstadoOutbox estado,
      @Param("limite") LocalDateTime limite
  );
}
