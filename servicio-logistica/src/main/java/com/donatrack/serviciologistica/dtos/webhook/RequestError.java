package com.donatrack.serviciologistica.dtos.webhook;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class RequestError {
  private String code;
  private String message;

  public RequestError(RequestError error) {
    this.code = error.getCode();
    this.message = error.getMessage();
  }
}
