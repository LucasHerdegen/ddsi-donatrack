package com.donatrack.serviciologistica.services;

public interface HMACService {
  boolean validar(String firma, String contenido);
}
