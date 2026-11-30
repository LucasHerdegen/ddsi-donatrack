package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntranteDto;
import com.donatrack.serviciodonaciones.dtos.donacionEntrante.DonacionEntrantePostDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaQuery;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.exceptions.UnauthenticatedException;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.security.JwtUser;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.security.SoloAdmin;
import com.donatrack.serviciodonaciones.services.DonacionService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/donaciones")
class DonacionesController {
  private final DonacionService donacionService;

  @SoloAdmin
  @PostMapping
  public ResponseEntity<DonacionEntranteDto> registrarDonacion(
      @Valid @RequestBody DonacionEntrantePostDto dto) {
    var donacion = donacionService.createDonacion(dto);

    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(donacion.id())
        .toUri();

    return ResponseEntity.created(location).body(donacion);
  }

  @GetMapping("/{id}")
  public ResponseEntity<DonacionEntranteDto> getDonacion(
      @JwtUser JwtUserDto user,
      @PathVariable Long id) {
    if (user == null) {
      throw new UnauthorizedAccessException("Usuario no autenticado");
    }
    var donacion = this.donacionService.getDonacion(id);
    boolean esDueno = donacion.donante() != null
        && Objects.equals(user.getId(), donacion.donante().getId());
    if (!esAdmin(user) && !esDueno) {
      throw new UnauthorizedAccessException("No tiene permisos para consultar esta donación");
    }
    return ResponseEntity.ok(donacion);
  }

  @SoloAdmin
  @PostMapping("/segmentadas/{id}/transiciones")
  public ResponseEntity<DonacionSegmentadaDto> changeDonacionState(
      @JwtUser JwtUserDto user,
      @PathVariable Long id,
      @Valid @RequestBody ComandoTransicionDto comandoTransicionDto) {
    if (!esAdmin(user)) {
      throw new UnauthorizedAccessException("User is not an administrator");
    }

    var donacion = this.donacionService.changeDonacionState(id, comandoTransicionDto);
    return ResponseEntity.ok(donacion);
  }

  private boolean esAdmin(JwtUserDto user) {
    if (user == null || user.getRol() == null) {
      return false;
    }
    String rol = normalizarRol(user.getRol());
    return "ADMIN".equalsIgnoreCase(rol) || "ADMINISTRADOR".equalsIgnoreCase(rol);
  }

  private boolean esDonante(JwtUserDto user) {
    if (user == null || user.getRol() == null) {
      return false;
    }
    return "DONANTE".equalsIgnoreCase(normalizarRol(user.getRol()));
  }

  private String normalizarRol(String rol) {
    return rol.trim().replaceFirst("^ROLE_", "");
  }

  private boolean esDonanteDueno(JwtUserDto user, DonacionSegmentadaDto dto) {
    return user != null
        && dto != null
        && dto.getDonante() != null
        && Objects.equals(user.getId(), dto.getDonante().getId());
  }

  private boolean esEntidadAsignada(JwtUserDto user, DonacionSegmentadaDto dto) {
    if (user == null || dto == null || dto.getEntidadBeneficiaria() == null) {
      return false;
    }
    return Objects.equals(user.getId(), dto.getEntidadBeneficiaria().getUsuarioId())
        || Objects.equals(user.getId(), dto.getEntidadBeneficiaria().getId());
  }

  private DonacionSegmentadaDto sinDatosPersonalesDonante(DonacionSegmentadaDto dto) {
    if (dto == null || dto.getDonante() == null) {
      return dto;
    }
    return new DonacionSegmentadaDto(
        dto.getFechaIngreso(),
        null,
        dto.getDescripcion(),
        dto.getBienes(),
        dto.getSubcategoria(),
        dto.getEntidadBeneficiaria(),
        dto.getCantidadItems(),
        dto.getId(),
        dto.getEstado(),
        dto.getJustificacion(),
        dto.getHistorialEstados(),
        dto.getFotos());
  }

  @GetMapping("/segmentadas")
  public ResponseEntity<Page<DonacionSegmentadaDto>> getDonacionesSegmentada(
      @JwtUser JwtUserDto user,
      @ModelAttribute DonacionSegmentadaQuery query) {
    boolean esConsultaEntregadasPublica =
        query.getEstado() == TipoEstadoDonacion.ENTREGADA && query.getDonanteId() == null;

    if (user == null) {
      if (!esConsultaEntregadasPublica) {
        throw new UnauthenticatedException(
            "Se requiere autenticación para consultar donaciones en ese estado");
      }
      var donaciones = this.donacionService.getDonacionesSegmentadas(query)
          .map(this::sinDatosPersonalesDonante);
      return ResponseEntity.ok(donaciones);
    }

    if (esAdmin(user)) {
      return ResponseEntity.ok(this.donacionService.getDonacionesSegmentadas(query));
    }

    if (esDonante(user) && Objects.equals(query.getDonanteId(), user.getId())) {
      return ResponseEntity.ok(this.donacionService.getDonacionesSegmentadas(query));
    }

    if (esConsultaEntregadasPublica) {
      var donaciones = this.donacionService.getDonacionesSegmentadas(query)
          .map(dto -> esDonanteDueno(user, dto) ? dto : sinDatosPersonalesDonante(dto));
      return ResponseEntity.ok(donaciones);
    }

    throw new UnauthorizedAccessException("No tiene permisos para consultar estas donaciones");
  }

  @GetMapping("/segmentadas/{id}")
  public ResponseEntity<DonacionSegmentadaDto> getDonacionSegmentadaById(
      @JwtUser JwtUserDto user,
      @PathVariable Long id) {
    if (user == null) {
      throw new UnauthenticatedException("Usuario no autenticado");
    }
    DonacionSegmentadaDto dto = this.donacionService.getDonacionSegmentadaById(id);
    if (esAdmin(user) || esDonanteDueno(user, dto)) {
      return ResponseEntity.ok(dto);
    }
    if (esEntidadAsignada(user, dto)) {
      return ResponseEntity.ok(sinDatosPersonalesDonante(dto));
    }
    throw new UnauthorizedAccessException("No tiene permisos para consultar esta donación");
  }

  @SoloAdmin
  @DeleteMapping("/{id}")
  public ResponseEntity<DonacionEntranteDto> deleteDonacionEntrante(@PathVariable Long id) {
    var donacion = this.donacionService.deleteDonacionEntrante(id);
    return ResponseEntity.ok(donacion);
  }
}
