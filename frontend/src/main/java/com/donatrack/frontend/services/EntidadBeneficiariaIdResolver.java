package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

/** Resuelve el ID de usuario autenticado al ID del perfil de entidad beneficiaria. */
@Slf4j
@Component
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification = "RestClient es un componente singleton inyectado por Spring")
public class EntidadBeneficiariaIdResolver {

  private final RestClient restClient;

  public EntidadBeneficiariaIdResolver() {
    this.restClient = null;
  }

  @Autowired
  public EntidadBeneficiariaIdResolver(RestClient restClient) {
    this.restClient = restClient;
  }

  public Long resolver(Long idUsuario) {
    if (idUsuario == null) {
      throw new ResponseStatusException(
          HttpStatus.UNAUTHORIZED,
          "No hay usuario autenticado en sesión");
    }

    if (restClient != null) {
      try {
        EntidadBeneficiariaDto entidad = restClient.get()
            .uri("/api/entidades-beneficiarias/usuario/{usuarioId}", idUsuario)
            .retrieve()
            .body(EntidadBeneficiariaDto.class);
        if (entidad != null && entidad.id() != null) {
          return entidad.id();
        }
      } catch (HttpClientErrorException.NotFound ex) {
        log.debug(
            "Entidad no encontrada por idUsuario {}, usando modelo 1:1 como fallback",
            idUsuario);
      } catch (RestClientException ex) {
        log.warn(
            "No se pudo resolver dinámicamente la entidad del usuario {}, usando fallback 1:1: {}",
            idUsuario,
            ex.getMessage());
      }
    }

    return idUsuario;
  }
}
