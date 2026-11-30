package com.donatrack.serviciologistica.repositories;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;
import org.bson.types.ObjectId;

public interface EntregasRepository {
  EntregaDiaria getEntregaDiaria(ObjectId id);

  EntregaDiaria getEntregaDiariaByEntregaId(Long entregaId);

  List<EntregaDiaria> getEntregasDiarias(LocalDate fecha);

  List<EntregaDiaria> getEntregasDiarias();

  Entrega getEntrega(Long id);

  Entrega getEntregaPorCodigo(String codigo);

  void guardarEntregaDiaria(EntregaDiaria entregaDiaria);

  List<Entrega> getEntregas();

  List<Entrega> getEntregas(Predicate<? super Entrega> predicate);

  void guardarEntrega(Entrega entrega);
}
