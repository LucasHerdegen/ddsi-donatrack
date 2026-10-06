package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.services.DonanteService;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DonantesController.class)
class DonantesControllerTest
{
  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private DonanteService donanteService;

  @MockitoBean
  private DonacionService donacionService;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void getDonante_ShouldReturnOk_WhenDonanteExists() throws Exception
  {
    Long donanteId = 1L;
    DonanteDto responseDto = DonanteDto.builder()
        .id(donanteId)
        .tipoDonante(TipoDonante.PERSONA)
        .nombre("Lucas")
        .build();

    when(donanteService.getDonante(donanteId)).thenReturn(responseDto);

    mockMvc.perform(get("/api/donantes/{id}", donanteId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(donanteId))
        .andExpect(jsonPath("$.nombre").value("Lucas"));
  }

  @Test
  void getDonantes_ShouldReturnList() throws Exception
  {
    DonanteDto donante1 = DonanteDto.builder().id(1L).tipoDonante(TipoDonante.PERSONA).nombre("Lucas").build();
    List<DonanteDto> list = List.of(donante1);

    when(donanteService.getDonantes()).thenReturn(list);

    mockMvc.perform(get("/api/donantes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$.length()").value(1));
  }

  @Test
  void createDonante_ShouldReturnCreated() throws Exception
  {
    DonantePostDto postDto = new DonantePostDto();
    postDto.setTipoDonante(TipoDonante.PERSONA);
    postDto.setNombre("Lucas");
    postDto.setDocumento(1212L);

    DonanteDto responseDto = DonanteDto.builder()
        .id(1L)
        .tipoDonante(TipoDonante.PERSONA)
        .nombre("Lucas")
        .documento(1212L)
        .build();

    when(donanteService.createDonante(any(DonantePostDto.class))).thenReturn(responseDto);

    mockMvc.perform(post("/api/donantes")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(postDto)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.nombre").value("Lucas"));
  }

  @Test
  void updateDonante_ShouldReturnOk() throws Exception
  {
    Long donanteId = 1L;
    DonantePostDto postDto = new DonantePostDto();
    postDto.setTipoDonante(TipoDonante.PERSONA);
    postDto.setNombre("Lucas Updated");

    DonanteDto responseDto = DonanteDto.builder()
        .id(donanteId)
        .tipoDonante(TipoDonante.PERSONA)
        .nombre("Lucas Updated")
        .build();

    when(donanteService.updateDonante(eq(donanteId), any(DonantePostDto.class))).thenReturn(responseDto);

    mockMvc.perform(put("/api/donantes/{id}", donanteId)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(postDto)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(donanteId))
        .andExpect(jsonPath("$.nombre").value("Lucas Updated"));
  }

  @Test
  void deleteDonante_ShouldReturnNoContent() throws Exception
  {
    Long donanteId = 1L;

    mockMvc.perform(delete("/api/donantes/{id}", donanteId))
        .andExpect(status().isNoContent());
  }

  @Test
  void getDonacionesByDonanteId_ShouldReturnOk() throws Exception
  {
    Long donanteId = 1L;
    DonacionSegmentadaDto donacionDto = new DonacionSegmentadaDto(
        LocalDate.now(), null, "Donacion de prueba", null, null, null, 0, 100L, "EN_DEPOSITO", null, null
    );
    List<DonacionSegmentadaDto> list = List.of(donacionDto);

    when(donacionService.getDonacionesByDonanteId(donanteId)).thenReturn(list);

    mockMvc.perform(get("/api/donantes/{id}/donaciones", donanteId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(100))
        .andExpect(jsonPath("$[0].descripcion").value("Donacion de prueba"));
  }
}
