package com.donatrack.serviciodonaciones.exceptions;

public class UnauthorizedAccessException extends RuntimeException
{
  public UnauthorizedAccessException(String message)
  {
    super(message);
  }
}
