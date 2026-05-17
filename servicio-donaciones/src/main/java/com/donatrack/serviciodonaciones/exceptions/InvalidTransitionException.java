package com.donatrack.serviciodonaciones.exceptions;

public class InvalidTransitionException extends RuntimeException
{
  public InvalidTransitionException(String message)
  {
    super(message);
  }
}
