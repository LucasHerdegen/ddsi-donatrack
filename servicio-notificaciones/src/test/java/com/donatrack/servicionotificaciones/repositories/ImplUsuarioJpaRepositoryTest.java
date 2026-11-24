package com.donatrack.servicionotificaciones.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.repositories.inmemory.ImplUsuarioJpaRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;

class ImplUsuarioJpaRepositoryTest {

  @Test
  void findWithDayGreaterThan_IgnoraUsuariosSinFechaUltimaDonacionYFiltraInactivos() {
    UsuarioJpaRepository jpaRepo = mock(UsuarioJpaRepository.class);

    Usuario sinFecha = new Usuario();
    sinFecha.setId(17L);
    sinFecha.setFechaUltimaDonancion(null);

    Usuario reciente = new Usuario();
    reciente.setId(3L);
    reciente.setFechaUltimaDonancion(Date.from(Instant.now().minus(2, ChronoUnit.DAYS)));

    Usuario inactivo = new Usuario();
    inactivo.setId(12L);
    inactivo.setFechaUltimaDonancion(Date.from(Instant.now().minus(35, ChronoUnit.DAYS)));

    when(jpaRepo.findAll()).thenReturn(List.of(sinFecha, reciente, inactivo));

    ImplUsuarioJpaRepository repo = new ImplUsuarioJpaRepository(jpaRepo);
    List<Usuario> resultado = repo.findWithDayGreaterThan(15);

    assertEquals(1, resultado.size());
    assertEquals(12L, resultado.get(0).getId());
  }

  @Test
  void findAdministradores_DelegaEnJpaRepository() {
    UsuarioJpaRepository jpaRepo = mock(UsuarioJpaRepository.class);
    Usuario admin = new Usuario();
    admin.setId(1L);
    admin.setRol("ADMIN");
    when(jpaRepo.findAdministradores()).thenReturn(List.of(admin));

    ImplUsuarioJpaRepository repo = new ImplUsuarioJpaRepository(jpaRepo);
    List<Usuario> resultado = repo.findAdministradores();

    assertEquals(1, resultado.size());
    assertEquals(1L, resultado.get(0).getId());
  }
}
