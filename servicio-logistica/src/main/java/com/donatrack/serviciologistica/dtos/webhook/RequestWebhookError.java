package com.donatrack.serviciologistica.dtos.webhook;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Getter
@SuppressFBWarnings("EI_EXPOSE_REP")
public class RequestWebhookError extends RequestWebhookBase {
  @SuppressFBWarnings(value = "UWF_UNWRITTEN_FIELD", justification = "Inicializado por Jackson")
  private RequestError error;

  public RequestError getError() {
    return this.error != null ? new RequestError(this.error) : null;
  }
}
