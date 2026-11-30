package com.donatrack.servicioincentivos.controllers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.donatrack.servicioincentivos.domain.ranking.Ranking;
import com.donatrack.servicioincentivos.handlers.GlobalExceptionHandler;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.RankingRepository;
import com.donatrack.servicioincentivos.services.implem.RankingServiceImplem;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class RankingPeriodoControllerTest {

  private final RankingRepository repository = mock(RankingRepository.class);
  private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new RankingController(
          new RankingServiceImplem(repository, mock(DonanteRepository.class))))
      .setControllerAdvice(new GlobalExceptionHandler())
      .build();

  @ParameterizedTest
  @ValueSource(ints = {0, 13})
  void rechazaMesInvalido(int mes) throws Exception {
    mvc.perform(get("/api/ranking/2026/{mes}", mes))
        .andExpect(status().isBadRequest())
        .andExpect(content().string(
            "Período de ranking inválido (%d/2026). El mes debe estar entre 1 y 12."
                .formatted(mes)));
    verifyNoInteractions(repository);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 12})
  void consultaMesValido(int mes) throws Exception {
    LocalDate fecha = LocalDate.of(2026, mes, 1);
    when(repository.getRanking(fecha)).thenReturn(Optional.of(new Ranking(fecha, List.of())));

    mvc.perform(get("/api/ranking/2026/{mes}", mes)).andExpect(status().isOk());
  }

  @Test
  void devuelve404ParaUnPeriodoValidoSinRanking() throws Exception {
    mvc.perform(get("/api/ranking/2026/6")).andExpect(status().isNotFound());
  }
}
