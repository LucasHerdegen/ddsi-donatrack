package com.donatrack.serviciologistica.exceptions;

public class InvalidTransitionException extends RuntimeException
{
  public InvalidTransitionException(String message)
  {
    super(message);
  }
}
