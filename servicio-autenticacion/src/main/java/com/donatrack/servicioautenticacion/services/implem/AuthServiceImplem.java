package com.donatrack.servicioautenticacion.services.implem;

import com.donatrack.servicioautenticacion.domain.Rol;
import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.dtos.AuthDto;
import com.donatrack.servicioautenticacion.dtos.CambiarPasswordRequestDto;
import com.donatrack.servicioautenticacion.dtos.GithubUserDto;
import com.donatrack.servicioautenticacion.dtos.RefreshTokenRequestDto;
import com.donatrack.servicioautenticacion.dtos.SocialLoginDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioLoginDto;
import com.donatrack.servicioautenticacion.dtos.UsuarioPostDto;
import com.donatrack.servicioautenticacion.events.UsuarioRegistradoEvent;
import com.donatrack.servicioautenticacion.exceptions.UsuarioAlreadyExistsException;
import com.donatrack.servicioautenticacion.repositories.UsuariosRepository;
import com.donatrack.servicioautenticacion.services.AuthService;
import com.donatrack.servicioautenticacion.services.JwtService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@RequiredArgsConstructor
@Service
public class AuthServiceImplem implements AuthService
{
  private final UsuariosRepository usuariosRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;
  private final ApplicationEventPublisher applicationEventPublisher;

  @Value("${app.oauth2.google.client-id:}")
  private String googleClientId;

  @Value("${security.bcrypt.bulk-strength:6}")
  private int bulkBcryptStrength = 6;

  private volatile PasswordEncoder bulkPasswordEncoder;

  private PasswordEncoder obtenerBulkPasswordEncoder() {
    PasswordEncoder encoder = this.bulkPasswordEncoder;
    if (encoder == null) {
      int strength = Math.max(4, Math.min(12, this.bulkBcryptStrength));
      encoder = new BCryptPasswordEncoder(strength);
      this.bulkPasswordEncoder = encoder;
    }
    return encoder;
  }

  @Override
  @Transactional
  public void registrarDesdeImportacion(UsuarioPostDto usuarioPostDto) {
    Optional<Usuario> existenteOpt = usuariosRepository.findByEmail(usuarioPostDto.email())
        .or(() -> usuariosRepository.findByUsername(usuarioPostDto.username()));

    if (existenteOpt.isPresent()) {
      Usuario existente = existenteOpt.get();
      applicationEventPublisher.publishEvent(new UsuarioRegistradoEvent(
          existente.getId(), existente.getEmail(), existente.getRol().name()));
      return;
    }

    String password = obtenerBulkPasswordEncoder().encode(usuarioPostDto.password());
    Usuario usuario = new Usuario(
        usuarioPostDto.username(), usuarioPostDto.email(), password, usuarioPostDto.rol());
    this.usuariosRepository.save(usuario);

    applicationEventPublisher.publishEvent(new UsuarioRegistradoEvent(
        usuario.getId(), usuario.getEmail(), usuario.getRol().name()));
  }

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

    String accessToken = this.jwtService.generateToken(claims, usuario);
    String refreshToken = this.jwtService.generateRefreshToken(usuario);

    return new AuthDto(
        accessToken,
        refreshToken,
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

    String accessToken = this.jwtService.generateToken(claims, usuario);
    String refreshToken = this.jwtService.generateRefreshToken(usuario);

    return new AuthDto(
        accessToken,
        refreshToken,
        "Bearer",
        this.jwtService.getJwtExpiration()
    );
  }
 
  @Override
  @Transactional
  public AuthDto socialLogin(SocialLoginDto dto)
  {
    SocialUserInfo info = resolverUsuarioSocial(dto);

    Usuario usuario = this.usuariosRepository.findByEmail(info.email()).orElseGet(() -> {
      Usuario nuevo = new Usuario();

      String candidateUsername = info.username();
      if (this.usuariosRepository.findByUsername(candidateUsername).isPresent()) {
        candidateUsername = candidateUsername + "_" + (System.currentTimeMillis() % 10000);
      }

      nuevo.setUsername(candidateUsername);
      nuevo.setEmail(info.email());
      nuevo.setRol(Rol.DONANTE);
      nuevo.setCuentaBloqueada(false);
      nuevo.setIntentosFallidos(0);

      Usuario guardado = this.usuariosRepository.save(nuevo);
      this.applicationEventPublisher.publishEvent(new UsuarioRegistradoEvent(
          guardado.getId(), guardado.getEmail(), guardado.getRol().name()));
      return guardado;
    });

    Map<String, Object> claims = Map.of(
        "id", usuario.getId(),
        "username", usuario.getUsername(),
        "email", usuario.getEmail(),
        "rol", usuario.getRol()
    );

    String accessToken = this.jwtService.generateToken(claims, usuario);
    String refreshToken = this.jwtService.generateRefreshToken(usuario);

    return new AuthDto(
        accessToken,
        refreshToken,
        "Bearer",
        this.jwtService.getJwtExpiration()
    );
  }

  @Override
  public AuthDto refreshToken(RefreshTokenRequestDto refreshTokenRequestDto)
  {
    String refreshToken = refreshTokenRequestDto.refreshToken();
    if (refreshToken == null || refreshToken.isBlank())
      throw new BadCredentialsException("El refresh token no puede estar vacio");

    if (!this.jwtService.isRefreshToken(refreshToken))
      throw new BadCredentialsException("El token proporcionado no es un refresh token valido");

    String username = this.jwtService.extractUsername(refreshToken);

    Usuario usuario = this.usuariosRepository.findByUsername(username)
        .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

    if (usuario.getCuentaBloqueada() != null && usuario.getCuentaBloqueada())
      throw new BadCredentialsException("La cuenta de usuario se encuentra bloqueada");

    return generarAuthDto(usuario);
  }

  @Override
  @Transactional
  public AuthDto cambiarPassword(Long usuarioId, CambiarPasswordRequestDto request) {
    Usuario usuario = this.usuariosRepository.findById(usuarioId)
        .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

    if (Boolean.TRUE.equals(usuario.getCuentaBloqueada()) && !usuario.isAccountNonLocked()) {
      throw new BadCredentialsException("La cuenta de usuario se encuentra bloqueada");
    }

    if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
      throw new IllegalArgumentException(
          "Esta cuenta utiliza inicio de sesión externo y no tiene contraseña local configurada");
    }

    if (!this.passwordEncoder.matches(request.passwordActual(), usuario.getPassword())) {
      throw new IllegalArgumentException("La contraseña actual es incorrecta");
    }

    if (request.nuevaPassword().equals(request.passwordActual())) {
      throw new IllegalArgumentException("La nueva contraseña debe ser distinta a la actual");
    }

    usuario.setPassword(this.passwordEncoder.encode(request.nuevaPassword()));
    this.usuariosRepository.save(usuario);

    return generarAuthDto(usuario);
  }

  private AuthDto generarAuthDto(Usuario usuario) {
    Map<String, Object> claims = Map.of(
        "id", usuario.getId(),
        "username", usuario.getUsername(),
        "email", usuario.getEmail(),
        "rol", usuario.getRol()
    );

    String newAccessToken = this.jwtService.generateToken(claims, usuario);
    String newRefreshToken = this.jwtService.generateRefreshToken(usuario);

    return new AuthDto(
        newAccessToken,
        newRefreshToken,
        "Bearer",
        this.jwtService.getJwtExpiration()
    );
  }

  private SocialUserInfo resolverGoogle(String idTokenString)
  {
    try {
      GoogleIdTokenVerifier.Builder verifierBuilder = new GoogleIdTokenVerifier.Builder(
          GoogleNetHttpTransport.newTrustedTransport(),
          GsonFactory.getDefaultInstance());

      if (this.googleClientId != null && !this.googleClientId.isBlank() && !"dommie".equalsIgnoreCase(this.googleClientId)) {
        verifierBuilder.setAudience(Collections.singletonList(this.googleClientId));
      }

      GoogleIdTokenVerifier verifier = verifierBuilder.build();

      GoogleIdToken idToken = verifier.verify(idTokenString);
      if (idToken == null) {
        throw new IllegalArgumentException("El id_token de Google es inválido o está expirado");
      }

      GoogleIdToken.Payload payload = idToken.getPayload();
      String email = payload.getEmail();
      String name = (String) payload.get("name");
      if (name == null || name.isBlank()) {
        name = email.split("@")[0];
      }

      return new SocialUserInfo(email, name);
    } catch (IllegalArgumentException e) {
      throw e;
    } catch (Exception e) {
      throw new RuntimeException("Error al verificar el token de Google: " + e.getMessage(), e);
    }
  }

  private SocialUserInfo resolverGithub(String accessToken)
  {
    GithubUserDto user = RestClient.create()
        .get()
        .uri("https://api.github.com/user")
        .header("Authorization", "Bearer " + accessToken)
        .header("Accept", "application/vnd.github+json")
        .header("X-GitHub-Api-Version", "2022-11-28")
        .retrieve()
        .body(GithubUserDto.class);

    if (user == null) {
      throw new RuntimeException("No se pudo obtener información del usuario de GitHub");
    }

    String email = user.email();
    if (email == null || email.isBlank()) {
      email = user.login() + "@github.com";
    }

    String username = (user.name() != null && !user.name().isBlank())
        ? user.name()
        : user.login();

    return new SocialUserInfo(email, username);
  }

  protected SocialUserInfo resolverUsuarioSocial(SocialLoginDto dto) {
    return switch (dto.provider().toUpperCase(Locale.forLanguageTag("es"))) {
      case "GOOGLE" -> resolverGoogle(dto.token());
      case "GITHUB" -> resolverGithub(dto.token());
      default -> throw new IllegalArgumentException(
          "Proveedor OAuth2 no soportado: " + dto.provider());
    };
  }

  public record SocialUserInfo(String email, String username) {}
}
