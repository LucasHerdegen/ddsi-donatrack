package com.donatrack.servicionotificaciones.controllers;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDonacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.service.interfaces.DonanteService;
import com.donatrack.servicionotificaciones.service.interfaces.IncentivosService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DonanteController.class)
public class DonanteControllerTest
{

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper mapper;

  @MockitoBean
  private DonanteService donanteService;

  @MockitoBean
  private IncentivosService incentivosService;

  @Test
  @DisplayName("Al realizar un POST al endpoint /donante/donaciones se debe devolver un codigo de estado ok y llamar a DonanteService")
  void postDonaciones() throws Exception
  {
    NotificacionDonacionRequest donacionRequest = new NotificacionDonacionRequest(5501L);

    this.mockMvc.perform(
            post("/api/notificaciones/donante/donaciones")
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(donacionRequest)))
        .andExpect(status().isOk());

    ArgumentCaptor<NotificacionDonacionRequest> captor = ArgumentCaptor.forClass(NotificacionDonacionRequest.class);
    verify(donanteService).notificarDonacion(captor.capture());

    Assertions.assertEquals(5501L, captor.getValue().idUsuario());
  }

  @Test
  @DisplayName("Al realizar un POST al endpoint /donante/asignaciones se debe devolver un codigo de estado ok y llamar a DonanteService")
  void postAsignaciones() throws Exception
  {
    NotificacionAsignacionRequest asignacionRequest = new NotificacionAsignacionRequest();
    asignacionRequest.setIdUsuario(5501L);
    asignacionRequest.setEntidad("Comedor Los Piletones");

    this.mockMvc.perform(
            post("/api/notificaciones/donante/asignaciones")
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(asignacionRequest)))
        .andExpect(status().isOk());

    ArgumentCaptor<NotificacionAsignacionRequest> captor = ArgumentCaptor.forClass(NotificacionAsignacionRequest.class);
    verify(donanteService).notificarAsignacion(captor.capture());

    Assertions.assertEquals(5501L, captor.getValue().getIdUsuario());
    Assertions.assertEquals("Comedor Los Piletones", captor.getValue().getEntidad());
  }

  @Test
  @DisplayName("Al realizar un POST al endpoint /donante/misiones se debe devolver un codigo de estado ok y llamar a DonanteService")
  void postMisiones() throws Exception
  {
    NotificacionMisionRequest misionRequest = new NotificacionMisionRequest();
    misionRequest.setIdUsuario(7702L);
    misionRequest.setMision("Primera donacion de mobiliario completada");

    this.mockMvc.perform(
            post("/api/notificaciones/donante/misiones")
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(misionRequest)))
        .andExpect(status().isOk());

    ArgumentCaptor<NotificacionMisionRequest> captor = ArgumentCaptor.forClass(NotificacionMisionRequest.class);
    verify(donanteService).notificarMisionCumplida(captor.capture());

    Assertions.assertEquals(7702L, captor.getValue().getIdUsuario());
    Assertions.assertEquals("Primera donacion de mobiliario completada", captor.getValue().getMision());
  }

  @Test
  @DisplayName("Al realizar un POST al endpoint /donante/categorias se debe devolver un codigo de estado ok y llamar a DonanteService")
  void postCategorias() throws Exception
  {
    NotificacionCategoriaRequest categoriaRequest = new NotificacionCategoriaRequest();
    categoriaRequest.setIdUsuario(8804L);
    categoriaRequest.setCategoria("Donante de Platino");

    this.mockMvc.perform(
            post("/api/notificaciones/donante/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(categoriaRequest)))
        .andExpect(status().isOk());

    ArgumentCaptor<NotificacionCategoriaRequest> captor = ArgumentCaptor.forClass(NotificacionCategoriaRequest.class);
    verify(donanteService).notificarCambioCategoria(captor.capture());

    Assertions.assertEquals(8804L, captor.getValue().getIdUsuario());
    Assertions.assertEquals("Donante de Platino", captor.getValue().getCategoria());
  }

  @Test
  @DisplayName("Al realizar un POST al endpoint /donante/insignia se debe devolver un codigo de estado ok y llamar a IncentivosService")
  void postInsignia() throws Exception
  {
    NotificacionInsignia insigniaRequest = new NotificacionInsignia();
    insigniaRequest.setIdUsuario(5501L);
    insigniaRequest.setNombreInsignia("Gran Protector de Merenderos");

    this.mockMvc.perform(
            post("/api/notificaciones/donante/insignia")
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(insigniaRequest)))
        .andExpect(status().isOk());

    ArgumentCaptor<NotificacionInsignia> captor = ArgumentCaptor.forClass(NotificacionInsignia.class);
    verify(incentivosService).notificarInsignia(captor.capture());

    Assertions.assertEquals(5501L, captor.getValue().getIdUsuario());
    Assertions.assertEquals("Gran Protector de Merenderos", captor.getValue().getNombreInsignia());
  }
}
