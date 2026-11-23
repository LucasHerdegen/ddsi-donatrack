package com.donatrack.frontend.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.TipoDonante;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DtoLegibleTest {

  @Test
  @DisplayName("DonanteDto.generoLegible traduce códigos internos a etiquetas en español")
  void generoLegibleFormateaValoresConocidosYNulos() {
    DonanteDto masculino = new DonanteDto(
        1L, "Ana", "Pérez", null, 123L, "MASCULINO", null, null, null, TipoDonante.PERSONA);
    DonanteDto prefieroNo = new DonanteDto(
        2L, "Leo", "Díaz", null, 456L, "PREFIERO_NO_DECIRLO", null, null, null,
        TipoDonante.PERSONA);
    DonanteDto nulo = new DonanteDto(
        3L, "Luz", "Gómez", null, 789L, null, null, null, null, TipoDonante.PERSONA);

    assertThat(masculino.generoLegible()).isEqualTo("Masculino");
    assertThat(prefieroNo.generoLegible()).isEqualTo("Prefiero no decirlo");
    assertThat(nulo.generoLegible()).isEqualTo("No informado");
  }

  @Test
  @DisplayName("NotificacionDto.tipoLegible traduce tipos internos de notificación")
  void tipoLegibleFormateaValores() {
    assertThat(new NotificacionDto(1L, "T", "M", "Hoy", false, "DONACION").tipoLegible())
        .isEqualTo("Donación");
    assertThat(new NotificacionDto(2L, "T", "M", "Hoy", false, "MISION").tipoLegible())
        .isEqualTo("Misión");
    assertThat(new NotificacionDto(3L, "T", "M", "Hoy", false, "INFO").tipoLegible())
        .isEqualTo("Información");
    assertThat(new NotificacionDto(4L, "T", "M", "Hoy", false, null).tipoLegible())
        .isEqualTo("Notificación");
  }
}
