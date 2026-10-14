package com.donatrack.servicioautenticacion.services;

import com.donatrack.servicioautenticacion.domain.Rol;
import com.donatrack.servicioautenticacion.domain.Usuario;
import com.donatrack.servicioautenticacion.services.implem.JwtServiceImplem;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest
{
  private JwtServiceImplem jwtService;
  private Usuario usuario;

  @BeforeEach
  void setUp()
  {
    this.jwtService = new JwtServiceImplem();
    ReflectionTestUtils.setField(this.jwtService, "secretKey", "oUmDLUfDCp9OiWe2YkbmiL6ISaL4O/ufhLT6E2lEHbI3im6nrMFaNLN6IL/GiB/JJP2lM2GdOTvA+yopUW/7Ew==");
    ReflectionTestUtils.setField(this.jwtService, "jwtExpiration", 3600L);
    ReflectionTestUtils.setField(this.jwtService, "jwtRefreshExpiration", 604800L);

    this.usuario = new Usuario("usuarioPrueba", "prueba@test.com", "pass", Rol.DONANTE);
  }

  @Test
  void generateRefreshTokenGeneraTokenValidoConTipoRefresh()
  {
    String refreshToken = this.jwtService.generateRefreshToken(this.usuario);

    assertThat(refreshToken).isNotBlank();
    assertThat(this.jwtService.isRefreshToken(refreshToken)).isTrue();
    assertThat(this.jwtService.extractUsername(refreshToken)).isEqualTo("usuarioPrueba");
    assertThat(this.jwtService.isTokenValid(refreshToken, this.usuario)).isFalse();
  }

  @Test
  void generateTokenGeneraAccessTokenValidoYNoEsRefreshToken()
  {
    String accessToken = this.jwtService.generateToken(Map.of("rol", "DONANTE"), this.usuario);

    assertThat(accessToken).isNotBlank();
    assertThat(this.jwtService.isTokenValid(accessToken, this.usuario)).isTrue();
    assertThat(this.jwtService.isRefreshToken(accessToken)).isFalse();
  }

  @Test
  void tokenInvalidoLanzaJwtException()
  {
    assertThatThrownBy(() -> this.jwtService.isRefreshToken("token-invalido"))
        .isInstanceOf(JwtException.class);
    assertThatThrownBy(() -> this.jwtService.isTokenValid("token-invalido", this.usuario))
        .isInstanceOf(JwtException.class);
  }
}
