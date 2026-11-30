package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NecesidadDtoJsonTest {
  @Test
  void deserializaRespuestaApiDeNecesidades() throws Exception {
    String json = """
        {
          "id":1,
          "nombre":"Fideos",
          "descripcion":"Para comedor",
          "subCategoria":{"id":10,"nombre":"No perecederos","categoria":{"id":1,"nombre":"Alimentos"}},
          "cantidadSolicitada":10,
          "cantidadRecibida":0,
          "esRecurrente":false,
          "esUrgente":true,
          "fechaCreacion":"2026-11-09"
        }
        """;
    ObjectMapper om = new ObjectMapper().registerModule(new JavaTimeModule());
    om.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    NecesidadDto dto = om.readValue(json, NecesidadDto.class);
    assertEquals(1L, dto.id());
    assertEquals("Fideos", dto.nombre());
    assertEquals("Para comedor", dto.descripcion());
    assertNotNull(dto.subCategoria());
    assertEquals("No perecederos", dto.subCategoria().nombre());
    assertEquals(10, dto.cantidadSolicitada());
    assertNotNull(dto.fechaCreacion());
  }
}
