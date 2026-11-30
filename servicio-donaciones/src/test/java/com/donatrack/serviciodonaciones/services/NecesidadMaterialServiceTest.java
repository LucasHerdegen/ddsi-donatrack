package com.donatrack.serviciodonaciones.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.PeriodicidadNecesidad;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialRequestDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.SubcategoriaRefDto;
import com.donatrack.serviciodonaciones.exceptions.SubcategoriaNullException;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import com.donatrack.serviciodonaciones.mappers.NecesidadMapper;
import com.donatrack.serviciodonaciones.repositories.DonacionSegmentadaRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.services.implem.NecesidadMaterialServiceImplem;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NecesidadMaterialServiceTest {

  @Mock
  private EntidadBeneficiariaRepository entidadBeneficiariaRepository;

  @Mock
  private SubcategoriaRepository subcategoriaRepository;

  @Mock
  private NecesidadMaterialRepository necesidadMaterialRepository;

  @Mock
  private NecesidadMapper necesidadMapper;

  @Mock
  private DonacionSegmentadaRepository donacionSegmentadaRepository;

  @InjectMocks
  private NecesidadMaterialServiceImplem service;

  @Test
  @DisplayName("Happy Path: registra necesidad extraordinaria y fuerza cantidadRecibida inicial 0")
  void testRegistrarNecesidadExitosamente() {
    EntidadBeneficiaria entidad =
        new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
    entidad.setId(1L);
    entidad.setNecesidades(new ArrayList<>());

    Subcategoria subcategoria = new Subcategoria("Alimentos no perecederos", null, 10L);

    NecesidadMaterialRequestDto request = NecesidadMaterialRequestDto.builder()
        .nombre("Arroz y fideos")
        .descripcion("Arroz y fideos para el comedor")
        .subcategoria(new SubcategoriaRefDto(10L, "Alimentos no perecederos"))
        .cantidadSolicitada(50)
        .cantidadRecibida(25)
        .esUrgente(true)
        .esRecurrente(false)
        .motivo("Aumento de demanda invernal")
        .build();

    NecesidadMaterialDto dtoEsperado = NecesidadMaterialDto.builder()
        .id(5L)
        .nombre("Arroz y fideos")
        .descripcion("Arroz y fideos para el comedor")
        .cantidadSolicitada(50)
        .cantidadRecibida(0)
        .esRecurrente(false)
        .esUrgente(true)
        .build();

    when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
    when(subcategoriaRepository.findById(10L)).thenReturn(Optional.of(subcategoria));
    when(entidadBeneficiariaRepository.saveAndFlush(any(EntidadBeneficiaria.class)))
        .thenReturn(entidad);
    when(necesidadMapper.necesidadToNecesidadDto(
        any(NecesidadMaterial.class), eq(entidad), isNull()))
        .thenReturn(dtoEsperado);

    NecesidadMaterialDto resultado = service.registrarNecesidad(1L, request);

    assertNotNull(resultado);
    assertEquals(5L, resultado.id());
    assertEquals(50, resultado.cantidadSolicitada());
    assertEquals(0, entidad.getNecesidades().getFirst().getCantidadRecibida());
    assertEquals("Aumento de demanda invernal", entidad.getNecesidades().getFirst().getMotivo());
    verify(entidadBeneficiariaRepository).saveAndFlush(entidad);
  }

  @Test
  @DisplayName("Happy Path: registra necesidad recurrente semanal calculando ventana del período")
  void testRegistrarNecesidadRecurrenteCalculaPeriodo() {
    EntidadBeneficiaria entidad =
        new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
    entidad.setId(1L);
    entidad.setNecesidades(new ArrayList<>());

    Subcategoria subcategoria = new Subcategoria("Frescos y Lácteos", null, 11L);
    LocalDate hoy = LocalDate.now();

    NecesidadMaterialRequestDto request = NecesidadMaterialRequestDto.builder()
        .nombre("Leche semanal")
        .descripcion("Sachets para merienda")
        .subcategoria(new SubcategoriaRefDto(11L, "Frescos y Lácteos"))
        .cantidadSolicitada(30)
        .esRecurrente(true)
        .periodicidad(PeriodicidadNecesidad.SEMANAL)
        .fecha(hoy)
        .motivo("Debe descartarse en recurrentes")
        .build();

    when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
    when(subcategoriaRepository.findById(11L)).thenReturn(Optional.of(subcategoria));
    when(entidadBeneficiariaRepository.saveAndFlush(any(EntidadBeneficiaria.class)))
        .thenReturn(entidad);
    when(necesidadMapper.necesidadToNecesidadDto(
        any(NecesidadMaterial.class), eq(entidad), isNull()))
        .thenReturn(NecesidadMaterialDto.builder().id(8L).esRecurrente(true).build());

    service.registrarNecesidad(1L, request);

    NecesidadMaterial creada = entidad.getNecesidades().getFirst();
    assertEquals(PeriodicidadNecesidad.SEMANAL, creada.getPeriodicidad());
    assertEquals(hoy, creada.getFechaInicioPeriodo());
    assertEquals(hoy.plusDays(6), creada.getFechaFinPeriodo());
    assertNull(creada.getMotivo());
  }

  @Test
  @DisplayName("Failing Path: lanza SubcategoriaNullException si la subcategoría no existe")
  void testRegistrarNecesidadSubcategoriaInexistenteLanzaException() {
    EntidadBeneficiaria entidad =
        new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
    entidad.setId(1L);

    NecesidadMaterialRequestDto request = NecesidadMaterialRequestDto.builder()
        .nombre("Item inválido")
        .subcategoria(new SubcategoriaRefDto(999L, "Inexistente"))
        .cantidadSolicitada(10)
        .esRecurrente(false)
        .motivo("Prueba")
        .build();

    when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
    when(subcategoriaRepository.findById(999L)).thenReturn(Optional.empty());
    when(subcategoriaRepository.findByNombre("Inexistente")).thenReturn(null);

    assertThrows(
        SubcategoriaNullException.class,
        () -> service.registrarNecesidad(1L, request));
  }

  @Test
  void testRegistrarNecesidadEntidadNoEncontradaLanzaException() {
    NecesidadMaterialRequestDto request = new NecesidadMaterialRequestDto(
        null, "Arroz y fideos", null, null, 50, 0, false, false, null);

    when(entidadBeneficiariaRepository.findById(999L)).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> service.registrarNecesidad(999L, request));
    verify(entidadBeneficiariaRepository).findById(999L);
  }

  @Test
  @DisplayName("Happy Path: consulta sin filtros y renueva necesidad recurrente vencida on-read")
  void testGetNecesidadesPorEntidad_SinFiltros_RetornaTodasYRenuevaVencida() {
    EntidadBeneficiaria entidad =
        new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
    entidad.setId(1L);

    NecesidadMaterial n1 = new NecesidadMaterial();
    n1.setId(10L);
    n1.setDescripcion("Leche");
    n1.setCantidadSolicitada(20);
    n1.setCantidadRecibida(15);
    n1.setEsRecurrente(true);
    n1.setPeriodicidad(PeriodicidadNecesidad.SEMANAL);
    n1.setFechaInicioPeriodo(LocalDate.now().minusDays(10));
    n1.setFechaFinPeriodo(LocalDate.now().minusDays(4));

    NecesidadMaterial n2 = new NecesidadMaterial();
    n2.setId(11L);
    n2.setDescripcion("Arroz");
    n2.setCantidadSolicitada(30);

    entidad.setNecesidades(new ArrayList<>(List.of(n1, n2)));

    NecesidadMaterialDto dto1 = NecesidadMaterialDto.builder().id(10L).descripcion("Leche").build();
    NecesidadMaterialDto dto2 = NecesidadMaterialDto.builder().id(11L).descripcion("Arroz").build();

    when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
    when(necesidadMapper.necesidadToNecesidadDto(n1, entidad, null)).thenReturn(dto1);
    when(necesidadMapper.necesidadToNecesidadDto(n2, entidad, null)).thenReturn(dto2);

    List<NecesidadMaterialDto> resultado = service.getNecesidadesPorEntidad(1L, null);

    assertEquals(2, resultado.size());
    assertEquals("Leche", resultado.get(0).descripcion());
    assertEquals("Arroz", resultado.get(1).descripcion());
    assertEquals(0, n1.getCantidadRecibida());
    assertEquals(1, n1.getPeriodosRenovados());
    verify(necesidadMaterialRepository).save(n1);
  }

  @Test
  void testGetNecesidadesPorEntidad_ConPaginacion_RetornaSublista() {
    EntidadBeneficiaria entidad =
        new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
    entidad.setId(1L);

    NecesidadMaterial n1 = new NecesidadMaterial();
    n1.setId(10L);
    n1.setDescripcion("Leche");

    NecesidadMaterial n2 = new NecesidadMaterial();
    n2.setId(11L);
    n2.setDescripcion("Arroz");

    NecesidadMaterial n3 = new NecesidadMaterial();
    n3.setId(12L);
    n3.setDescripcion("Azucar");

    entidad.setNecesidades(new ArrayList<>(List.of(n1, n2, n3)));

    NecesidadMaterialDto dto2 = NecesidadMaterialDto.builder().id(11L).descripcion("Arroz").build();

    when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
    when(necesidadMapper.necesidadToNecesidadDto(n2, entidad, null)).thenReturn(dto2);

    NecesidadMaterialQueryDto query = NecesidadMaterialQueryDto.builder()
        .page(2)
        .size(1)
        .build();

    List<NecesidadMaterialDto> resultado = service.getNecesidadesPorEntidad(1L, query);

    assertEquals(1, resultado.size());
    assertEquals("Arroz", resultado.get(0).descripcion());
  }

  @Test
  void testGetNecesidadesPorEntidad_ConFiltros_RetornaFiltradas() {
    EntidadBeneficiaria entidad =
        new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
    entidad.setId(1L);

    NecesidadMaterial n1 = new NecesidadMaterial();
    n1.setId(10L);
    n1.setDescripcion("Ropa de abrigo");
    n1.setEsUrgente(true);

    NecesidadMaterial n2 = new NecesidadMaterial();
    n2.setId(11L);
    n2.setDescripcion("Juguetes");
    n2.setEsUrgente(false);

    entidad.setNecesidades(new ArrayList<>(List.of(n1, n2)));

    NecesidadMaterialDto dto1 = NecesidadMaterialDto.builder()
        .id(10L)
        .descripcion("Ropa de abrigo")
        .esUrgente(true)
        .build();

    when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
    when(necesidadMapper.necesidadToNecesidadDto(n1, entidad, null)).thenReturn(dto1);

    NecesidadMaterialQueryDto query = NecesidadMaterialQueryDto.builder()
        .descripcion("ropa")
        .esUrgente(true)
        .build();

    List<NecesidadMaterialDto> resultado = service.getNecesidadesPorEntidad(1L, query);

    assertEquals(1, resultado.size());
    assertEquals("Ropa de abrigo", resultado.get(0).descripcion());
  }

  @Test
  void testGetNecesidadesPorEntidad_EntidadNoEncontrada_LanzaException() {
    when(entidadBeneficiariaRepository.findById(999L)).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> service.getNecesidadesPorEntidad(999L, null));
  }

  @Test
  @DisplayName("Happy y Failing Paths: aumentarCantidadNecesidad valida pertenencia, cierre y monto")
  void testAumentarCantidadNecesidad() {
    EntidadBeneficiaria entidad =
        new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
    entidad.setId(1L);

    NecesidadMaterial necesidad = new NecesidadMaterial();
    necesidad.setId(10L);
    necesidad.setCantidadSolicitada(20);
    necesidad.setCantidadRecibida(5);
    necesidad.setEsRecurrente(false);

    when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
    when(entidadBeneficiariaRepository.existeNecesidadEnEntidad(1L, 10L)).thenReturn(true);
    when(necesidadMaterialRepository.findById(10L)).thenReturn(Optional.of(necesidad));

    service.aumentarCantidadNecesidad(1L, 10L, 35);
    ArgumentCaptor<NecesidadMaterial> captor = ArgumentCaptor.forClass(NecesidadMaterial.class);
    verify(necesidadMaterialRepository).save(captor.capture());
    assertEquals(35, captor.getValue().getCantidadSolicitada());

    assertThrows(
        IllegalArgumentException.class,
        () -> service.aumentarCantidadNecesidad(1L, 10L, 35));

    necesidad.setCantidadRecibida(35);
    assertThrows(
        IllegalArgumentException.class,
        () -> service.aumentarCantidadNecesidad(1L, 10L, 50));

    when(entidadBeneficiariaRepository.existeNecesidadEnEntidad(1L, 99L)).thenReturn(false);
    assertThrows(
        IllegalArgumentException.class,
        () -> service.aumentarCantidadNecesidad(1L, 99L, 50));
  }

  @Test
  @DisplayName("Seguridad: validarAccesoEntidad bloquea a otra entidad y permite dueña o ADMIN")
  void testValidarAccesoEntidad() {
    EntidadBeneficiaria entidad =
        new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
    entidad.setId(1L);
    entidad.setUsuarioId(17L);

    when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));

    JwtUserDto duena = JwtUserDto.builder().id(17L).rol("ENTIDAD_BENEFICIARIA").build();
    JwtUserDto otraEntidad = JwtUserDto.builder().id(18L).rol("ENTIDAD_BENEFICIARIA").build();
    JwtUserDto admin = JwtUserDto.builder().id(1L).rol("ADMIN").build();

    service.validarAccesoEntidad(1L, duena);
    service.validarAccesoEntidad(1L, admin);
    assertThrows(
        UnauthorizedAccessException.class,
        () -> service.validarAccesoEntidad(1L, otraEntidad));
  }

  @Test
  @DisplayName("Happy Path: getNecesidadesPorEntidad mapea cantidadEnCamino cuando hay envíos")
  void testGetNecesidadesPorEntidad_MapeaCantidadEnCamino() {
    EntidadBeneficiaria entidad =
        new EntidadBeneficiaria("Comedor", new Ubicacion(-34.0, -58.0, "Escobar", ""));
    entidad.setId(17L);

    NecesidadMaterial n1 = new NecesidadMaterial();
    n1.setId(4L);
    n1.setCantidadSolicitada(100);
    n1.setCantidadRecibida(60);
    entidad.setNecesidades(new ArrayList<>(List.of(n1)));

    NecesidadMaterialDto dtoConEnCamino = NecesidadMaterialDto.builder()
        .id(4L)
        .cantidadSolicitada(100)
        .cantidadRecibida(60)
        .cantidadRestante(40)
        .cantidadEnCamino(30)
        .build();

    when(entidadBeneficiariaRepository.findById(17L)).thenReturn(Optional.of(entidad));
    when(donacionSegmentadaRepository.sumarCantidadesComprometidasPorNecesidades(any(), any()))
        .thenReturn(List.<Object[]>of(new Object[] {4L, 30L}));
    when(necesidadMapper.necesidadToNecesidadDto(n1, entidad, null, 30))
        .thenReturn(dtoConEnCamino);

    List<NecesidadMaterialDto> resultado = service.getNecesidadesPorEntidad(17L, null);

    assertEquals(1, resultado.size());
    assertEquals(30, resultado.getFirst().cantidadEnCamino());
    verify(necesidadMapper).necesidadToNecesidadDto(n1, entidad, null, 30);
  }

  @Test
  @DisplayName("H-03: si nombre viene vacío, resolverNombre acota descripcion a 120 caracteres")
  void testRegistrarNecesidad_NombreVacioAcotaFallbackDescripcion() {
    EntidadBeneficiaria entidad =
        new EntidadBeneficiaria("ONG Test", new Ubicacion(-34.0, -58.0, "Barrio", ""));
    entidad.setId(1L);
    entidad.setNecesidades(new ArrayList<>());

    Subcategoria subcategoria = new Subcategoria("Alimentos no perecederos", null, 10L);
    NecesidadMaterialRequestDto request = NecesidadMaterialRequestDto.builder()
        .nombre("   ")
        .descripcion("D".repeat(150))
        .subcategoria(new SubcategoriaRefDto(10L, "Alimentos no perecederos"))
        .cantidadSolicitada(5)
        .esRecurrente(false)
        .motivo("Urgencia")
        .build();

    when(entidadBeneficiariaRepository.findById(1L)).thenReturn(Optional.of(entidad));
    when(subcategoriaRepository.findById(10L)).thenReturn(Optional.of(subcategoria));
    when(entidadBeneficiariaRepository.saveAndFlush(any(EntidadBeneficiaria.class)))
        .thenReturn(entidad);
    when(necesidadMapper.necesidadToNecesidadDto(
        any(NecesidadMaterial.class), eq(entidad), isNull()))
        .thenReturn(NecesidadMaterialDto.builder().id(9L).build());

    service.registrarNecesidad(1L, request);

    assertEquals(120, entidad.getNecesidades().getFirst().getNombre().length());
  }
}
