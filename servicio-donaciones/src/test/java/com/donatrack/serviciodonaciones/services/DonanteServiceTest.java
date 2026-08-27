package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DonanteServiceTest
{
  @Autowired
  private DonanteService donanteService;

  @Test
  void createAndGetPersonaDonante()
  {
    DonantePostDto postDto = new DonantePostDto();
    postDto.setTipoDonante(TipoDonante.PERSONA);
    postDto.setNombre("Messi");
    postDto.setApellido("Lionel");
    postDto.setDocumento(1010L);

    DonanteDto created = donanteService.createDonante(postDto);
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
    DonantePostDto postDto = new DonantePostDto();
    postDto.setTipoDonante(TipoDonante.EMPRESA);
    postDto.setRazonSocial("AFA");
    postDto.setRubro("Futbol");

    DonanteDto created = donanteService.createDonante(postDto);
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
    assertFalse(donantes.isEmpty());
  }

  @Test
  void updateDonante()
  {
    DonantePostDto postDto = new DonantePostDto();
    postDto.setTipoDonante(TipoDonante.PERSONA);
    postDto.setNombre("Original");
    postDto.setDocumento(1L);
    
    DonanteDto created = donanteService.createDonante(postDto);

    DonantePostDto updateDto = new DonantePostDto();
    updateDto.setTipoDonante(TipoDonante.PERSONA);
    updateDto.setNombre("Updated");
    updateDto.setDocumento(1L);

    DonanteDto updated = donanteService.updateDonante(created.getId(), updateDto);
    assertEquals("Updated", updated.getNombre());
    
    DonanteDto found = donanteService.getDonante(created.getId());
    assertEquals("Updated", found.getNombre());
  }

  @Test
  void deleteDonante()
  {
    DonantePostDto postDto = new DonantePostDto();
    postDto.setTipoDonante(TipoDonante.PERSONA);
    postDto.setNombre("To be deleted");
    postDto.setDocumento(2L);
    
    DonanteDto created = donanteService.createDonante(postDto);
    
    donanteService.deleteDonante(created.getId());
    
    assertThrows(DonanteNullException.class, () -> donanteService.getDonante(created.getId()));
  }
}
