package com.donatrack.servicionotificaciones.dto.webhooks;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TwilioEstadoMensajeRequest(
    @JsonProperty("MessageSid")
    String sid,
    @JsonProperty("MessageStatus")
    String estado,
    @JsonProperty("ErrorCode")
    String mensajeError
) {
}
