package com.donatrack.servicioautenticacion.controllers;

import com.donatrack.servicioautenticacion.domain.Rol;
import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.CambiarPasswordRequestDto;
import com.donatrack.servicioautenticacion.dtos.RefreshTokenRequestDto;
import com.donatrack.servicioautenticacion.dtos.SocialLoginDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioLoginDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;
import com.donatrack.servicioautenticacion.services.AuthService;
import jakarta.validation.Valid;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
class AuthController {

  private static final Set<Rol> ROLES_PRIVILEGIADOS = Set.of(Rol.ADMIN, Rol.CHOFER);

  private final AuthService authService;

  @PostMapping("/register")
  public ResponseEntity<AuthDto> register(
      @Valid @RequestBody UsuarioPostDto usuarioPostDto,
      @AuthenticationPrincipal Usuario solicitante) {
    if (ROLES_PRIVILEGIADOS.contains(usuarioPostDto.rol())) {
      if (solicitante == null) {
        throw new InsufficientAuthenticationException(
            "Se requiere autenticacion de administrador para registrar el rol "
                + usuarioPostDto.rol());
      }
      if (solicitante.getRol() != Rol.ADMIN) {
        throw new AccessDeniedException(
            "Solo un administrador puede registrar usuarios con rol " + usuarioPostDto.rol());
      }
    }
    return ResponseEntity.ok(this.authService.register(usuarioPostDto));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthDto> login(@Valid @RequestBody UsuarioLoginDto usuarioLoginDto)
      throws Exception {
    return ResponseEntity.ok(this.authService.login(usuarioLoginDto));
  }

  @PostMapping("/social-login")
  public ResponseEntity<AuthDto> socialLogin(@Valid @RequestBody SocialLoginDto socialLoginDto) {
    return ResponseEntity.ok(this.authService.socialLogin(socialLoginDto));
  }

  @PostMapping("/refresh")
  public ResponseEntity<AuthDto> refresh(
      @Valid @RequestBody RefreshTokenRequestDto refreshTokenRequestDto) {
    return ResponseEntity.ok(this.authService.refreshToken(refreshTokenRequestDto));
  }

  @PutMapping("/password")
  public ResponseEntity<AuthDto> cambiarPassword(
      @Valid @RequestBody CambiarPasswordRequestDto request,
      @AuthenticationPrincipal Usuario usuario) {
    if (usuario == null) {
      throw new InsufficientAuthenticationException(
          "Se requiere autenticacion para cambiar la contraseña");
    }
    return ResponseEntity.ok(this.authService.cambiarPassword(usuario.getId(), request));
  }

  @GetMapping("/me")
  public ResponseEntity<UsuarioDto> getUser(@AuthenticationPrincipal Usuario usuario) {
    return ResponseEntity.ok(
        new UsuarioDto(
            usuario.getId(), usuario.getUsername(), usuario.getEmail(), usuario.getRol().toString())
    );
  }
}
