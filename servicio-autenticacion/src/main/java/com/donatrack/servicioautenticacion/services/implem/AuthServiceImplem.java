package com.donatrack.servicioautenticacion.services.implem;

import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;
import com.donatrack.servicioautenticacion.exceptions.UsuarioAlreadyExistsException;
import com.donatrack.servicioautenticacion.repositories.UsuariosRepository;
import com.donatrack.servicioautenticacion.services.AuthService;
import com.donatrack.servicioautenticacion.services.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class AuthServiceImplem implements AuthService
{
  private final UsuariosRepository usuariosRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  @Override
  public AuthDto register(UsuarioPostDto usuarioPostDto)
  {
    if (usuariosRepository.existsUsuarioByEmail(usuarioPostDto.email()) ||
        usuariosRepository.existsUsuarioByUsername(usuarioPostDto.username()))
      throw new UsuarioAlreadyExistsException("Ya existe un usuario con ese username o email");

    var password = this.passwordEncoder.encode(usuarioPostDto.password());

    var usuario = new Usuario(usuarioPostDto.username(), usuarioPostDto.email(), password, usuarioPostDto.rol());

    this.usuariosRepository.save(usuario);

    Map<String, Object> claims = Map.of(
        "id", usuario.getId(),
        "username", usuario.getUsername(),
        "email", usuario.getEmail(),
        "rol", usuario.getRol()
    );

    return new AuthDto(this.jwtService.generateToken(claims, usuario),
        "Bearer",
        this.jwtService.getJwtExpiration()
    );
  }
}
