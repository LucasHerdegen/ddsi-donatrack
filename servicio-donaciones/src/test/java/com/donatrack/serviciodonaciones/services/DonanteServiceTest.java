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

import com.donatrack.serviciodonaciones.domain.donantes.DonantePendiente;
import com.donatrack.serviciodonaciones.repositories.DonantePendienteRepository;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@SpringBootTest
class DonanteServiceTest
{
  private static final String CSV_HEADER = "TipoPersona,TipoDoc,Documento,Nombre/Razon Social,Email,Telefono\n";
  private static final Duration TIMEOUT_IMPORTACION = Duration.ofSeconds(10);

  @Autowired
  private DonanteService donanteService;

  @Autowired
  private DonantePendienteRepository donantePendienteRepository;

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

  @Test
  void importarDonantesCsv_ShouldPersistirPendientes_WhenCsvIsValid() throws InterruptedException
  {
    String csv = CSV_HEADER
        + "HUMANA,DNI,30111222,Ana Csv,ana.importcsv@test.com,+54 11 1111-1111\n"
        + "JURIDICA,CUIT,30-71234567-8,Empresa Csv SA,empresa.importcsv@test.com,+54 11 2222-2222\n";

    donanteService.importarDonantesCsv(csv.getBytes(StandardCharsets.UTF_8));

    assertTrue(esperarPendiente("ana.importcsv@test.com", TIMEOUT_IMPORTACION));
    assertTrue(esperarPendiente("empresa.importcsv@test.com", TIMEOUT_IMPORTACION));

    DonantePendiente persona = donantePendienteRepository.findByEmail("ana.importcsv@test.com").orElseThrow();
    assertEquals("Ana", persona.getNombre());
    assertEquals("Csv", persona.getApellido());
    assertEquals(30111222L, persona.getDocumento());
    assertNotNull(persona.getPasswordGenerada());
  }

  @Test
  void importarDonantesCsv_ShouldNoPersistirNada_WhenUnaFilaEsInvalida() throws InterruptedException
  {
    String csv = CSV_HEADER
        + "HUMANA,DNI,30333444,Valida Csv,valida.rollbackcsv@test.com,+54 11 3333-3333\n"
        + "MARCIANA,DNI,30555666,Invalida Csv,invalida.rollbackcsv@test.com,+54 11 4444-4444\n";

    donanteService.importarDonantesCsv(csv.getBytes(StandardCharsets.UTF_8));

    // La importacion es transaccional: la fila invalida debe revertir tambien la fila valida.
    assertFalse(esperarPendiente("valida.rollbackcsv@test.com", Duration.ofSeconds(3)));
    assertTrue(donantePendienteRepository.findByEmail("invalida.rollbackcsv@test.com").isEmpty());
  }

  private boolean esperarPendiente(String email, Duration timeout) throws InterruptedException
  {
    long limite = System.nanoTime() + timeout.toNanos();
    while (System.nanoTime() < limite)
    {
      if (donantePendienteRepository.findByEmail(email).isPresent())
        return true;
      Thread.sleep(100);
    }
    return false;
  }
}
