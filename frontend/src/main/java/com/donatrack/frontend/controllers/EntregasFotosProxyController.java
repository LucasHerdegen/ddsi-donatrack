package com.donatrack.frontend.controllers;

import java.net.URI;
import java.time.Duration;
import java.util.Objects;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@RestController
public class EntregasFotosProxyController {

  private final RestClient restClient;

  public EntregasFotosProxyController(RestClient restClient) {
    this.restClient = Objects.requireNonNull(restClient, "restClient").mutate().build();
  }

  @GetMapping("/api/entregas/{id}/fotos/{index}")
  public ResponseEntity<byte[]> obtenerFotoEntrega(
      @PathVariable Long id,
      @PathVariable int index) {
    try {
      ResponseEntity<byte[]> respuesta = this.restClient.get()
          .uri("/api/entregas/{id}/fotos/{index}", id, index)
          .retrieve()
          .toEntity(byte[].class);

      if (respuesta.getStatusCode().is3xxRedirection()) {
        URI location = respuesta.getHeaders().getLocation();
        if (location != null) {
          return ResponseEntity.status(HttpStatus.FOUND)
              .location(location)
              .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
              .build();
        }
      }

      byte[] cuerpo = respuesta.getBody();
      if (cuerpo == null || cuerpo.length == 0) {
        return ResponseEntity.notFound().build();
      }

      MediaType contentType = respuesta.getHeaders().getContentType();
      MediaType mediaTypeFinal = contentType != null ? contentType : MediaType.IMAGE_JPEG;

      return ResponseEntity.ok()
          .contentType(mediaTypeFinal)
          .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
          .body(cuerpo);
    } catch (HttpClientErrorException.NotFound ex) {
      return ResponseEntity.notFound().build();
    } catch (RestClientException ex) {
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
  }
}
