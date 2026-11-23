package com.donatrack.serviciologistica.domain.inbox;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;

@Getter
@Setter
@NoArgsConstructor
@Entity("inbox_rutas")
@SuppressFBWarnings(
    value = {"EI_EXPOSE_REP", "EI_EXPOSE_REP2"},
    justification = "ObjectId y LocalDateTime representan entidades y tipos de fecha inmutables"
)
public class RutaInbox {

  @Id
  private ObjectId id;

  private String requestId;
  private String eventType;
  private String payload;
  private String firmaHmac;
  private EstadoInbox estado;
  private int intentos;
  private int maxIntentos;
  private LocalDateTime fechaRecepcion;
  private LocalDateTime fechaProcesamiento;
  private LocalDateTime proximoIntento;
  private String ultimoError;

  public RutaInbox(
      String requestId,
      String eventType,
      String payload,
      String firmaHmac,
      int maxIntentos) {
    this.requestId = requestId;
    this.eventType = eventType;
    this.payload = payload;
    this.firmaHmac = firmaHmac;
    this.estado = EstadoInbox.PENDIENTE;
    this.intentos = 0;
    this.maxIntentos = maxIntentos;
    this.fechaRecepcion = LocalDateTime.now();
    this.proximoIntento = LocalDateTime.now();
  }
}
