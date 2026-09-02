package com.donatrack.serviciologistica.dtos.webhook;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "event_type",
    visible = true
)

@JsonSubTypes({
    @JsonSubTypes.Type(value = RequestWebhookError.class, name = "routing.failed"),
    @JsonSubTypes.Type(value = RequestWebhookSuccess.class, name = "routing.completed")
})

@RequiredArgsConstructor
@Getter
@SuppressFBWarnings(value = "UWF_UNWRITTEN_FIELD", justification = "Inicializado por Jackson")
public abstract class RequestWebhookBase {
  @JsonProperty("event_id")
  private String eventId;

  @JsonProperty("event_type")
  private String eventType;

  @JsonProperty("request_id")
  private String requestId;

  private OffsetDateTime timestamp;
}
