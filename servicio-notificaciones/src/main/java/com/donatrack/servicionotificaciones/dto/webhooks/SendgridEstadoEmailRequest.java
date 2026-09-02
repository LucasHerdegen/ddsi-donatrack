package com.donatrack.servicionotificaciones.dto.webhooks;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SendgridEstadoEmailRequest(
    String email,
    String event,
    String timestamp,

    @JsonProperty("sg_messge_id")
    String sgMessageId,

    String response,
    String ip,
    String tls,

    @JsonProperty("id_notificacion")
    Long idNotificacion
) {
}
