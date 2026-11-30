package com.donatrack.servicioautenticacion.services;

import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.CambiarPasswordRequestDto;
import com.donatrack.servicioautenticacion.dtos.RefreshTokenRequestDto;
import com.donatrack.servicioautenticacion.dtos.SocialLoginDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioLoginDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;

public interface AuthService {
  AuthDto register(UsuarioPostDto usuarioPostDto);

  void registrarDesdeImportacion(UsuarioPostDto usuarioPostDto);

  AuthDto login(UsuarioLoginDto usuarioLoginDto) throws Exception;

  AuthDto socialLogin(SocialLoginDto socialLoginDto);

  AuthDto refreshToken(RefreshTokenRequestDto refreshTokenRequestDto);

  AuthDto cambiarPassword(Long usuarioId, CambiarPasswordRequestDto request);
}
