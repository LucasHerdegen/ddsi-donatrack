package com.donatrack.serviciologistica.controllers;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import com.donatrack.serviciologistica.dtos.rutas.ParadaRutaDto;
import com.donatrack.serviciologistica.dtos.rutas.PuntoDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDiariaDto;
import com.donatrack.serviciologistica.services.EntregasService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EntregasControllerTest
{

  private MockMvc mockMvc;

  @Mock
  private EntregasService entregasService;

  @InjectMocks
  private EntregasController entregasController;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @BeforeEach
  void setUp()
  {
    mockMvc = MockMvcBuilders.standaloneSetup(entregasController).build();
  }

  @Test
  void obtenerRutasDiariasHoy_ShouldReturnRutas_WhenExist() throws Exception
  {
    RutaDiariaDto ruta = new RutaDiariaDto(
        "6520a0000000000000000001",
        "AB 123 CD",
        new PuntoDto(-34.3556, -58.42015),
        List.of(new ParadaRutaDto(1, "Calle Asborno 840", -34.35115, -58.78980))
    );

    when(entregasService.obtenerRutasDiarias(any(LocalDate.class))).thenReturn(List.of(ruta));

    mockMvc.perform(get("/api/entregas/diarias/hoy"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].camionId").value("6520a0000000000000000001"))
        .andExpect(jsonPath("$[0].patente").value("AB 123 CD"))
        .andExpect(jsonPath("$[0].deposito.latitud").value(-34.3556))
        .andExpect(jsonPath("$[0].paradas[0].numero").value(1));
  }

  @Test
  void empezarTraslado_ShouldReturnOk_WhenValidRequest() throws Exception
  {
    ObjectId entregaDiariaId = new ObjectId();

    doNothing().when(entregasService).empezarTraslado(entregaDiariaId);

    mockMvc.perform(post("/api/entregas/diarias/{id}/traslado", entregaDiariaId))
        .andExpect(status().isOk())
        .andExpect(content().string("Los estados de las entregas fueron actualizados con exito"));
  }

  @Test
  void cargarFotos_ShouldReturnOk_WhenValidRequest() throws Exception
  {
    Long entregaId = 1L;
    EntregaConfirmadaDto dto = new EntregaConfirmadaDto(List.of("foto1.jpg", "foto2.jpg"));
    EntregaDto responseDto = new EntregaDto();

    when(entregasService.cargarFotos(eq(entregaId), any(EntregaConfirmadaDto.class))).thenReturn(responseDto);

    mockMvc.perform(post("/api/entregas/{id}/fotos", entregaId)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isOk());
  }

  @Test
  void registrarFalla_ShouldReturnOk_WhenValidRequest() throws Exception
  {
    Long entregaId = 1L;
    EntregaDto responseDto = new EntregaDto();

    when(entregasService.registrarFalla(entregaId, null)).thenReturn(responseDto);

    mockMvc.perform(post("/api/entregas/{id}/falla", entregaId))
        .andExpect(status().isOk());
  }

  @Test
  void registrarFalla_ShouldPassMotivo_WhenBodyProvided() throws Exception
  {
    Long entregaId = 1L;
    String motivo = "Se tocó timbre reiteradas veces y no hubo respuesta";
    EntregaDto responseDto = new EntregaDto();

    when(entregasService.registrarFalla(entregaId, motivo)).thenReturn(responseDto);

    mockMvc.perform(post("/api/entregas/{id}/falla", entregaId)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"motivo\":\"" + motivo + "\"}"))
        .andExpect(status().isOk());
  }

  @Test
  void regresarDeposito_ShouldReturnOk_WhenValidRequest() throws Exception
  {
    Long entregaId = 1L;
    EntregaDto responseDto = new EntregaDto();

    when(entregasService.regresarDeposito(entregaId)).thenReturn(responseDto);

    mockMvc.perform(post("/api/entregas/{id}/deposito", entregaId))
        .andExpect(status().isOk());
  }

  @Test
  void obtenerEntregasPorEstado_ShouldReturnOk_WhenValidRequest() throws Exception
  {
    TipoEstado tipoEstado = TipoEstado.NO_RECIBIDA;
    List<EntregaDto> responseList = List.of(new EntregaDto());

    when(entregasService.obtenerEntregasPorEstado(tipoEstado)).thenReturn(responseList);

    mockMvc.perform(get("/api/entregas")
            .param("tipoEstado", "NO_RECIBIDA"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));
  }
}
