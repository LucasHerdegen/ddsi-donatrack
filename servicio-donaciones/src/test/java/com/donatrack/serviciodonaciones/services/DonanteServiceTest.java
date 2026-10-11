package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteQuery;
import com.donatrack.serviciodonaciones.dtos.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import com.donatrack.serviciodonaciones.security.JwtUserDto;
import org.junit.jupiter.api.BeforeEach;

@SpringBootTest
class DonanteServiceTest
{
  @Autowired
  private DonanteService donanteService;

  private JwtUserDto jwtUserDto;

  @BeforeEach
  void setUp() {
      jwtUserDto = JwtUserDto.builder().id(999L).username("testuser").build();
  }

  @Test
  void createAndGetPersonaDonante()
  {
    DonantePostDto postDto = new DonantePostDto(TipoDonante.PERSONA, null, null, "Messi", "Lionel", 1010L, null, null, null);

    DonanteDto created = donanteService.createDonante(jwtUserDto.getId(), postDto);
    assertNotNull(created.getId());
    assertEquals(TipoDonante.PERSONA, created.getTipoDonante());
    assertEquals("Messi", created.getNombre());

    DonanteDto found = donanteService.getDonante(created.getId());
    assertEquals("Messi", found.getNombre());
    assertEquals("Lionel", found.getApellido());
  }

  @Test
  void createAndGetJuridicoDonante()
  {
    DonantePostDto postDto = new DonantePostDto(TipoDonante.EMPRESA, "AFA", "Futbol", null, null, null, null, null, null);

    DonanteDto created = donanteService.createDonante(jwtUserDto.getId(), postDto);
    assertNotNull(created.getId());
    assertEquals(TipoDonante.EMPRESA, created.getTipoDonante());
    assertEquals("AFA", created.getRazonSocial());

    DonanteDto found = donanteService.getDonante(created.getId());
    assertEquals("AFA", found.getRazonSocial());
  }

  @Test
  void getAllDonantes()
  {
    List<DonanteDto> donantes = donanteService.getDonantes();
    assertNotNull(donantes);
  }

  @Test
  void updateDonante()
  {
    DonantePostDto postDto = new DonantePostDto(TipoDonante.PERSONA, null, null, "Original", null, 1L, null, null, null);
    DonanteDto created = donanteService.createDonante(jwtUserDto.getId(), postDto);

    DonantePostDto updateDto = new DonantePostDto(TipoDonante.PERSONA, null, null, "Updated", null, 1L, null, null, null);
    DonanteDto updated = donanteService.updateDonante(created.getId(), updateDto);
    assertEquals("Updated", updated.getNombre());
    
    DonanteDto found = donanteService.getDonante(created.getId());
    assertEquals("Updated", found.getNombre());
  }

  @Test
  void deleteDonante()
  {
    DonantePostDto postDto = new DonantePostDto(TipoDonante.PERSONA, null, null, "To be deleted", null, 2L, null, null, null);
    DonanteDto created = donanteService.createDonante(jwtUserDto.getId(), postDto);
    
    donanteService.deleteDonante(created.getId());
    
    assertThrows(DonanteNullException.class, () -> donanteService.getDonante(created.getId()));
  }

  @Test
  void getDonantesConFiltros_ShouldFilterByPartialNameAndSurname()
  {
    DonantePostDto postDto = new DonantePostDto(TipoDonante.PERSONA, null, null, "Lucas", "Gonzalez", 2020L, null, null, null);
    donanteService.createDonante(jwtUserDto.getId(), postDto);

    DonanteQuery query = DonanteQuery.builder()
        .nombre("Luc")
        .apellido("Gonz")
        .page(1)
        .size(10)
        .build();

    Page<DonanteDto> result = donanteService.getDonantes(query);
    assertNotNull(result);
    assertFalse(result.isEmpty());
    assertTrue(result.getContent().stream().anyMatch(d -> "Lucas".equals(d.getNombre()) && "Gonzalez".equals(d.getApellido())));
  }

  @Test
  void getDonantesConFiltros_ShouldReturnEmpty_WhenNoMatchFound()
  {
    DonanteQuery query = DonanteQuery.builder()
        .nombre("NombreInexistenteXYZ")
        .page(1)
        .size(10)
        .build();

    Page<DonanteDto> result = donanteService.getDonantes(query);
    assertNotNull(result);
    assertTrue(result.isEmpty());
    assertEquals(0, result.getTotalElements());
  }
}
