package com.donatrack.servicioautenticacion.exceptions;

public class UsuarioAlreadyExistsException extends RuntimeException
{
  public UsuarioAlreadyExistsException(String message)
  {
    super(message);
  }
}
