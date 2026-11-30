package com.donatrack.serviciodonaciones.services;

public interface ObjectStorageService {

  String almacenarImagen(String imagenBase64OUrl, String carpeta);
}
