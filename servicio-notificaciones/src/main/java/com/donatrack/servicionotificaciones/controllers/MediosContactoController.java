package com.donatrack.servicionotificaciones.controllers;

import com.donatrack.servicionotificaciones.dto.Security.JwtUser;
import com.donatrack.servicionotificaciones.dto.Security.JwtUserDto;
import com.donatrack.servicionotificaciones.dto.medios.GetMediosRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoResponse;
import com.donatrack.servicionotificaciones.service.interfaces.MediosContactoService;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/notificaciones/usuarios/medios")
class MediosContactoController {
  private final MediosContactoService service;

  public MediosContactoController(MediosContactoService service) {
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<MedioContactoResponse> postMedioContacto(
      @JwtUser JwtUserDto user,
      @RequestBody(required = false) MedioContactoRequest medio) {
    validarAccesoUsuario(medio != null ? medio.idUsuario() : null, user);
    MedioContactoResponse medioContactoResponse = this.service.crear(medio);
    URI uri = UriComponentsBuilder.fromUriString("/donante/medios").build().toUri();
    return ResponseEntity.created(uri).body(medioContactoResponse);
  }

  @GetMapping
  public ResponseEntity<List<MedioContactoResponse>> getMedioContactos(
      @JwtUser JwtUserDto user,
      @RequestBody(required = false) GetMediosRequest idDonante) {
    validarAccesoUsuario(idDonante != null ? idDonante.idUsuario() : null, user);
    var contactos = this.service.obtener(idDonante);
    return ResponseEntity.ok(contactos);
  }

  private void validarAccesoUsuario(Long usuarioObjetivoId, JwtUserDto user) {
    if (user == null || user.getId() == null) {
      throw new ResponseStatusException(
          HttpStatus.UNAUTHORIZED, "Autenticación requerida para gestionar medios de contacto");
    }
    if (usuarioObjetivoId == null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El idUsuario es obligatorio");
    }
    String rolNormalizado = user.getRol() == null
        ? ""
        : user.getRol().trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
    if ("ADMIN".equals(rolNormalizado) || "ADMINISTRADOR".equals(rolNormalizado)) {
      return;
    }
    if (!Objects.equals(usuarioObjetivoId, user.getId())) {
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN,
          "No tenés permiso para acceder o modificar medios de contacto de otro usuario");
    }
  }
}
