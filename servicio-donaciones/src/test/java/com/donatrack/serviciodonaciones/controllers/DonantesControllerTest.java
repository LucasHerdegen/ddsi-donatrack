package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.TipoDonante;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import com.donatrack.serviciodonaciones.services.DonanteService;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
  void getDonantePorId_ShouldReturnOk_WhenDonanteExists() throws Exception
  {
    Long donanteId = 1L;
    DonanteDto responseDto = DonanteDto.builder()
        .id(donanteId)
        .tipoDonante(TipoDonante.PERSONA)
        .nombre("Lucas")
        .build();

    when(donanteService.getDonante(donanteId)).thenReturn(responseDto);

    mockMvc.perform(get("/api/donantes/{id}", donanteId)
            .requestAttr("jwtClaims", Jwts.claims().add("id", 999L).build()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(donanteId))
        .andExpect(jsonPath("$.nombre").value("Lucas"));
  }

  @Test
  void getDonantePorId_ShouldReturnNotFound_WhenDonanteDoesNotExist() throws Exception
  {
    Long donanteId = 999L;

    when(donanteService.getDonante(donanteId))
        .thenThrow(new DonanteNullException("El donante no fue encontrado"));

    mockMvc.perform(get("/api/donantes/{id}", donanteId)
            .requestAttr("jwtClaims", Jwts.claims().add("id", 123L).build()))
        .andExpect(status().isNotFound())
        .andExpect(content().string("El donante no fue encontrado"));
  }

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

    mockMvc.perform(get("/api/donantes/me")
            .requestAttr("jwtClaims", Jwts.claims().add("id", donanteId).build()))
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
  void updateDonante_ShouldReturnOk() throws Exception
  {
    Long donanteId = 1L;
    DonantePostDto postDto = new DonantePostDto(TipoDonante.PERSONA, null, null, "Lucas Updated", null, null, null,
        null, null);

    DonanteDto responseDto = DonanteDto.builder()
        .id(donanteId)
        .tipoDonante(TipoDonante.PERSONA)
        .nombre("Lucas Updated")
        .build();

    when(donanteService.updateDonante(eq(donanteId), any(DonantePostDto.class))).thenReturn(responseDto);

    mockMvc.perform(put("/api/donantes/me")
            .requestAttr("jwtClaims", Jwts.claims().add("id", donanteId).build())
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
  void importarCsv_ShouldReturnAccepted_WhenCsvIsValid() throws Exception
  {
    MockMultipartFile file = new MockMultipartFile(
        "file", "donantes.csv", MediaType.TEXT_PLAIN_VALUE,
        "TipoPersona,TipoDoc,Documento,Nombre/Razón Social,Email,Teléfono\nHUMANA,DNI,12345678,Ana Pérez,ana@mail.com,+54 11 5555-5555".getBytes());

    mockMvc.perform(multipart("/api/donantes/csv")
            .file(file))
        .andExpect(status().isAccepted());
  }

  @Test
  void importarCsv_ShouldReturnBadRequest_WhenNotCsv() throws Exception
  {
    MockMultipartFile file = new MockMultipartFile(
        "file", "donantes.txt", MediaType.TEXT_PLAIN_VALUE, "some text".getBytes());

    mockMvc.perform(multipart("/api/donantes/csv")
            .file(file))
        .andExpect(status().isBadRequest());
  }

}
