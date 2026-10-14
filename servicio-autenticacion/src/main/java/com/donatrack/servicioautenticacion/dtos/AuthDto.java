package com.donatrack.servicioautenticacion.dtos;

public record AuthDto(
    String token,
    String refreshToken,
    String tokenType,
    Long expiresIn
)
{
  public AuthDto(String token, String tokenType, Long expiresIn)
  {
    this(token, null, tokenType, expiresIn);
  }
}
