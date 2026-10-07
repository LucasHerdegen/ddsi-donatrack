package com.donatrack.servicioautenticacion.services.implem;

import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioLoginDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;
import com.donatrack.servicioautenticacion.exceptions.UsuarioAlreadyExistsException;
import com.donatrack.servicioautenticacion.repositories.UsuariosRepository;
import com.donatrack.servicioautenticacion.services.AuthService;
import com.donatrack.servicioautenticacion.services.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import com.donatrack.servicioautenticacion.events.UsuarioRegistradoEvent;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@RequiredArgsConstructor
@Service
public class AuthServiceImplem implements AuthService
{
  private final UsuariosRepository usuariosRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;
  private final ApplicationEventPublisher applicationEventPublisher;

  @Override
  @Transactional
  public AuthDto register(UsuarioPostDto usuarioPostDto)
  {
    if (usuariosRepository.existsUsuarioByEmail(usuarioPostDto.email()) ||
        usuariosRepository.existsUsuarioByUsername(usuarioPostDto.username()))
      throw new UsuarioAlreadyExistsException("Ya existe un usuario con ese username o email");

    var password = this.passwordEncoder.encode(usuarioPostDto.password());

    var usuario = new Usuario(usuarioPostDto.username(), usuarioPostDto.email(), password, usuarioPostDto.rol());

    this.usuariosRepository.save(usuario);

    UsuarioRegistradoEvent event = new UsuarioRegistradoEvent(
        usuario.getId(), usuario.getEmail(), usuario.getRol().name()
    );
    applicationEventPublisher.publishEvent(event);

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

  public AuthDto login(UsuarioLoginDto usuarioLoginDto) throws Exception
  {
    var token = new UsernamePasswordAuthenticationToken(usuarioLoginDto.usernameOrEmail(), usuarioLoginDto.password());

    var auth = this.authenticationManager.authenticate(token);

    var usuario = (Usuario) auth.getPrincipal();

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
