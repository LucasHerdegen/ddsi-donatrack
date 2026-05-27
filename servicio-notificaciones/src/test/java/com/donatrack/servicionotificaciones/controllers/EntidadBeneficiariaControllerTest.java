package com.donatrack.servicionotificaciones.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionEntidadBeneficiariaRequest;
import com.donatrack.servicionotificaciones.service.interfaces.EntidadBeneficiariaService;
import com.donatrack.servicionotificaciones.service.interfaces.MediosContactoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EntidadBeneficiariaController.class)
public class EntidadBeneficiariaControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper mapper;

  @MockitoBean
  private EntidadBeneficiariaService entidadBeneficiariaService;

  @Test
  @DisplayName("Al realizar un POST al endpoint /entidad-beneficiaria/asignaciones con los datos de la asignacion se debe devolver un codigo de estado ok")
  void postEntidadBeneficiariaAsignaciones() throws Exception {
    NotificacionAsignacionEntidadBeneficiariaRequest asignacionEntidadBeneficiariaRequest = new NotificacionAsignacionEntidadBeneficiariaRequest(0L);

    this.mockMvc.perform(
        post("/entidad-beneficiaria/asignaciones")
            .contentType(MediaType.APPLICATION_JSON)
            .content(this.mapper.writeValueAsString(asignacionEntidadBeneficiariaRequest)))
        .andExpect(status().isOk());
  }
}
