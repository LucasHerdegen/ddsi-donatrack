package com.donatrack.servicioincentivos;

import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.domain.donante.CategoriaDonante;
import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.donante.ResultadoDonacion;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.domain.mision.Racha;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

//@SpringBootTest
class ServicioIncentivosApplicationTests {

	private Donante donante;
	private CategoriaDonante categoriaMock;

	@BeforeEach
	void setUp() {
		categoriaMock = mock(CategoriaDonante.class);
		donante = new Donante(1L, "Test Donante", categoriaMock);
	}



	@Test
	void nuevaDonacionAumentaMesesEnRachaSiNoDonoEnElMes() {
		assertEquals(0, donante.getMesesEnRacha());
		Donacion donacion = new Donacion(1L, null, "sanguche", EstadoDonacion.EN_DEPOSITO, LocalDate.now(), 4);
		when(categoriaMock.nuevaDonacion(donante, donacion)).thenReturn(new ResultadoDonacion(null, null));

		donante.nuevaDonacion(donacion);

		assertEquals(1, donante.getMesesEnRacha());
		assertTrue(donante.getHistorialDonaciones().contains(donacion));
	}

	@Test
	void misionRachaSeCompletaAlAlcanzarMesesEnRacha() {
		Mision racha = new Racha(1L, "Racha", "description", null, 2);
		donante.setMesesEnRacha(3);

		assertTrue(racha.estaCompletada(donante, null));
	}

	@Test
	void nuevaDonacionNoAumentaMesesEnRachaSiYaDonoEnElMes() {
		Donacion donacion1 = new Donacion(1L, null, "sanguche", EstadoDonacion.EN_DEPOSITO, LocalDate.now(), 4);
		when(categoriaMock.nuevaDonacion(donante, donacion1)).thenReturn(new ResultadoDonacion(null, null));
		donante.nuevaDonacion(donacion1);
		assertEquals(1, donante.getMesesEnRacha());

		Donacion donacion2 = new Donacion(2L, null, "sanguche", EstadoDonacion.EN_DEPOSITO, LocalDate.now(), 2);
		when(categoriaMock.nuevaDonacion(donante, donacion2)).thenReturn(new ResultadoDonacion(null, null));
		donante.nuevaDonacion(donacion2);

		assertEquals(1, donante.getMesesEnRacha());
	}
}