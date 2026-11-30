package com.donatrack.serviciologistica.listeners;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.donatrack.serviciologistica.dtos.bienes.BienDto;
import com.donatrack.serviciologistica.dtos.donaciones.DonacionAsignadaRequest;
import com.donatrack.serviciologistica.services.EntregasService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DonacionAsignadaListenerTest {

  @Test
  @DisplayName("Consume evento donacion.asignada y delega creacion idempotente de Entrega")
  void recibirDonacionAsignada_DelegaEnEntregasServiceYCachaErrores() {
    EntregasService entregasService = mock(EntregasService.class);
    DonacionAsignadaListener listener = new DonacionAsignadaListener(entregasService);

    BienDto bien = new BienDto("Sillas", "unidades", 10);
    DonacionAsignadaRequest evento = new DonacionAsignadaRequest(
        2L,
        4L,
        List.of(bien),
        "Calle Asborno 840",
        -34.35,
        -58.78,
        15.0,
        0.5,
        1L,
        17L);

    listener.recibirDonacionAsignada(evento);
    verify(entregasService).crearEntregaConDonacion(evento);

    doThrow(new RuntimeException("Mongo error")).when(entregasService)
        .crearEntregaConDonacion(evento);
    listener.recibirDonacionAsignada(evento);
  }

  @Test
  @DisplayName("Ignora evento nulo o sin donacionId")
  void recibirDonacionAsignada_Invalido_NoInvocaServicio() {
    EntregasService entregasService = mock(EntregasService.class);
    DonacionAsignadaListener listener = new DonacionAsignadaListener(entregasService);

    listener.recibirDonacionAsignada(null);
    listener.recibirDonacionAsignada(
        new DonacionAsignadaRequest(null, 4L, List.of(), "dest", 0, 0, 1, 1, 1L, 17L));

    verifyNoInteractions(entregasService);
  }

  @Test
  @DisplayName("Deserializa DonacionAsignadaRequest desde payload publicado en RabbitMQ con aliases")
  void deserializacion_CompatibleConPayloadEnriquecidoYAliases() throws Exception {
    ObjectMapper mapper = new ObjectMapper();

    String json = """
        {
          "donacionId": 5,
          "donanteId": 15,
          "idUsuario": 15,
          "entidadBeneficiariaId": 18,
          "entidadUsuarioId": 24,
          "entidadNombre": "Escuela Rural N° 10",
          "entidad": "Escuela Rural N° 10",
          "descripcionDonacion": "Pupitres dobles de madera",
          "destino": "Ruta Provincial 47 Km 12, Luján",
          "latitud": -34.5703,
          "longitud": -59.105,
          "pesoKg": 240.0,
          "volumenM3": 4.5,
          "deliveryCode": "ENT-005-LUJAN",
          "bienes": [
            {
              "descripcion": "Pupitres dobles",
              "magnitud": "unidades",
              "cantidad": 12
            }
          ]
        }
        """;

    DonacionAsignadaRequest req = mapper.readValue(json, DonacionAsignadaRequest.class);
    assertThat(req.donacionId()).isEqualTo(5L);
    assertThat(req.donanteId()).isEqualTo(15L);
    assertThat(req.entidadBeneficiariaId()).isEqualTo(18L);
    assertThat(req.entidadUsuarioId()).isEqualTo(24L);
    assertThat(req.entidadNombre()).isEqualTo("Escuela Rural N° 10");
    assertThat(req.descripcionDonacion()).isEqualTo("Pupitres dobles de madera");
    assertThat(req.destino()).isEqualTo("Ruta Provincial 47 Km 12, Luján");
    assertThat(req.latitud()).isEqualTo(-34.5703);
    assertThat(req.longitud()).isEqualTo(-59.105);
    assertThat(req.pesoKg()).isEqualTo(240.0);
    assertThat(req.volumenM3()).isEqualTo(4.5);
    assertThat(req.codigo()).isEqualTo("ENT-005-LUJAN");
    assertThat(req.bienes()).hasSize(1);
    assertThat(req.bienes().get(0).getDescripcion()).isEqualTo("Pupitres dobles");
    assertThat(req.bienes().get(0).getCantidad()).isEqualTo(12);
  }
}
