package com.donatrack.serviciodonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.Persona;
import com.donatrack.serviciodonaciones.domain.states.AsignacionRealizada;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.mappers.DonacionSegmentadaMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class TraceabilityTest
{

  @Autowired
  private DonacionSegmentadaMapper donacionSegmentadaMapper;

  @Test
  void testDonacionTraceability()
  {
    Donante donante = new Persona("Juan", 12345678, 1L);
    Subcategoria subcategoria = new Subcategoria("Alimentos", null, 1L);
    DonacionSegmentada donacion = new DonacionSegmentada(LocalDate.now(), donante, "Donacion test", List.of(),
        subcategoria);

    assertThat(donacion.getHistorialEstados()).hasSize(1);
    assertThat(donacion.getHistorialEstados().getFirst().getNombre()).isEqualTo("EnDeposito");
    assertThat(donacion.getHistorialEstados().getFirst().getFecha()).isNotNull();

    donacion.setEstado(new AsignacionRealizada());

    assertThat(donacion.getHistorialEstados()).hasSize(2);
    assertThat(donacion.getHistorialEstados().get(1).getNombre()).isEqualTo("AsignacionRealizada");

    DonacionSegmentadaDto dto = donacionSegmentadaMapper.donacionSegmentadaToDonacionSegmentadaDto(donacion);

    assertThat(dto.getHistorialEstados()).hasSize(2);
    assertThat(dto.getHistorialEstados().get(0).getNombre()).isEqualTo("EnDeposito");
    assertThat(dto.getHistorialEstados().get(1).getNombre()).isEqualTo("AsignacionRealizada");
    assertThat(dto.getHistorialEstados().get(1).getFecha()).isNotNull();
  }
}
