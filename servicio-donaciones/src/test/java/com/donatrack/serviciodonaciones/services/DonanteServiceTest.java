package com.donatrack.serviciodonaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.donatrack.serviciodonaciones.domain.donantes.DonantePendiente;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteQuery;
import com.donatrack.serviciodonaciones.dtos.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import com.donatrack.serviciodonaciones.repositories.DonantePendienteRepository;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;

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

  @Test
  void importarDonantesCsv_ShouldActualizarExistenteYDeduplicarEmails() throws InterruptedException {
    DonantePostDto existente = new DonantePostDto(
        TipoDonante.PERSONA, null, null, "NombreViejo", "ApellidoViejo",
        40999888L, null, null, null);
    donanteService.createDonante(88801L, existente);

    String csv = "\uFEFF" + CSV_HEADER
        + "HUMANA,DNI,40999888,NombreNuevo ApellidoNuevo,existente.csv@test.com,+54 11 5555-1111\n"
        + "JURIDICA,CUIT,30-71999888-1,Primera Razon SA,dup.csv@test.com,+54 11 5555-2222\n"
        + "JURIDICA,CUIT,30-71999888-2,Segunda Razon SA,dup.csv@test.com,+54 11 5555-3333\n";

    donanteService.importarDonantesCsv(csv.getBytes(StandardCharsets.UTF_8));

    assertTrue(esperarPendiente("dup.csv@test.com", TIMEOUT_IMPORTACION));

    DonanteDto actualizado = donanteService.getDonante(88801L);
    assertEquals("NombreNuevo", actualizado.getNombre());
    assertEquals("ApellidoNuevo", actualizado.getApellido());
    assertTrue(donantePendienteRepository.findByEmail("existente.csv@test.com").isEmpty());

    DonantePendiente deduplicado =
        donantePendienteRepository.findFirstByEmailOrderByIdDesc("dup.csv@test.com").orElseThrow();
    assertEquals("Segunda Razon SA", deduplicado.getRazonSocial());
    assertEquals(1, donantePendienteRepository.findAllByEmailIn(List.of("dup.csv@test.com")).size());
  }

  @Test
  void getDonantesConFiltros_ShouldFindJuridicoByRazonSocial() {
    DonantePostDto juridico = new DonantePostDto(
        TipoDonante.EMPRESA, "Santa Fe Industrial Fundacion", "Industria",
        null, null, 30522353503L, null, null, null);
    donanteService.createDonante(88802L, juridico);

    DonanteQuery query = DonanteQuery.builder()
        .busqueda("Santa Fe Industrial")
        .page(1)
        .size(10)
        .build();

    Page<DonanteDto> result = donanteService.getDonantes(query);
    assertFalse(result.isEmpty());
    assertTrue(result.getContent().stream()
        .anyMatch(d -> "Santa Fe Industrial Fundacion".equals(d.getRazonSocial())));
  }

  @Test
  void importarDonantesCsv_ShouldInsertarEnSublotesMultiFila_WhenSupera250Filas()
      throws InterruptedException {
    StringBuilder csv = new StringBuilder(CSV_HEADER);
    for (int i = 1; i <= 300; i++) {
      long doc = 51000000L + i;
      csv.append("HUMANA,DNI,")
          .append(doc)
          .append(",Persona Lote")
          .append(i)
          .append(",lote.sub.")
          .append(i)
          .append("@test.com,+54 11 5555-")
          .append(String.format("%04d", i))
          .append('\n');
    }

    donanteService.importarDonantesCsv(csv.toString().getBytes(StandardCharsets.UTF_8));

    assertTrue(esperarPendiente("lote.sub.300@test.com", TIMEOUT_IMPORTACION));

    DonantePendiente primero =
        donantePendienteRepository.findByEmail("lote.sub.1@test.com").orElseThrow();
    DonantePendiente ultimo =
        donantePendienteRepository.findByEmail("lote.sub.300@test.com").orElseThrow();

    assertEquals("Persona", primero.getNombre());
    assertEquals("Lote1", primero.getApellido());
    assertEquals(51000001L, primero.getDocumento());
    assertTrue(Boolean.TRUE.equals(primero.getOrigenMasivo()));

    assertEquals("Persona", ultimo.getNombre());
    assertEquals("Lote300", ultimo.getApellido());
    assertEquals(51000300L, ultimo.getDocumento());
    assertTrue(Boolean.TRUE.equals(ultimo.getOrigenMasivo()));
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
