package com.donatrack.serviciologistica.dtos.webhook;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Getter
@SuppressFBWarnings("EI_EXPOSE_REP")
public class RequestWebhookSuccess extends  RequestWebhookBase{
  @SuppressFBWarnings(value = "UWF_UNWRITTEN_FIELD", justification = "Inicializado por Jackson")
  private RequestData data;
}
