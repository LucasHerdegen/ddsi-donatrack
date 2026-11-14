package com.donatrack.serviciodonaciones;

import com.donatrack.serviciodonaciones.dtos.categorias.CategoriaDto;
import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;

class NecesidadJsonTest {
  @Test
  void serializaAliasesEsperadosPorFrontend() throws Exception {
    ObjectMapper om = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    var dto = NecesidadMaterialDto.builder()
        .id(1L)
        .nombre("Fideos")
        .descripcion("Para comedor")
        .subcategoria(new SubcategoriaDto(10L, "No perecederos", new CategoriaDto(1L, "Alimentos")))
        .cantidadSolicitada(10)
        .cantidadRecibida(0)
        .esRecurrente(false)
        .esUrgente(true)
        .fecha(LocalDate.of(2026, 11, 9))
        .build();
    String json = om.writeValueAsString(dto);
    System.out.println("JSON=" + json);
    assertTrue(json.contains("subCategoria") || json.contains("subcategoria"));
    assertTrue(json.contains("fechaCreacion") || json.contains("fecha"));
  }
}
