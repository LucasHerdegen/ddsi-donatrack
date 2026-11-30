package com.donatrack.serviciologistica.services;

public interface ObjectStorageService {

  String almacenarImagen(String imagenBase64OUrl, String carpeta);
}
