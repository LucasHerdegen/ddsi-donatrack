package com.donatrack.frontend.controllers;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ForbiddenControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  @DisplayName("GET /forbidden devuelve estado HTTP 403 sin exponer mensajes crudos")
  void forbiddenDevuelveStatus403YVista403() throws Exception {
    mockMvc.perform(get("/forbidden"))
        .andExpect(status().isForbidden())
        .andExpect(view().name("error/403"))
        .andExpect(content().string(containsString("Acceso restringido")))
        .andExpect(content().string(not(containsString("font-mono"))));
  }
}
