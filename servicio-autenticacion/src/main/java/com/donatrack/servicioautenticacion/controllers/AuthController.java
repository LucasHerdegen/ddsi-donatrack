package com.donatrack.servicioautenticacion.controllers;

import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioLoginDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;
import com.donatrack.servicioautenticacion.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
class AuthController
{
  private final AuthService authService;

  @PostMapping("/register")
  public ResponseEntity<AuthDto> register(@Valid @RequestBody UsuarioPostDto usuarioPostDto)
  {
    return ResponseEntity.ok(this.authService.register(usuarioPostDto));
  }

  @PostMapping("/login")
  public ResponseEntity<AuthDto> login(@Valid @RequestBody UsuarioLoginDto usuarioLoginDto) throws Exception
  {
    return ResponseEntity.ok(this.authService.login(usuarioLoginDto));
  }
}
