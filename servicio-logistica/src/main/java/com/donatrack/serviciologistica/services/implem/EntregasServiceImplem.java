package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.dtos.entregas.EntregaConfirmadaDto;
import com.donatrack.serviciologistica.exceptions.EntregaNullException;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.EntregasService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class EntregasServiceImplem implements EntregasService
{
  private final EntregasRepository entregasRepository;

  @Override
  public void empezarTraslado(Long entregaDiariaId)
  {
    var entregaDiaria = this.entregasRepository.getEntregaDiaria(entregaDiariaId);

    if (entregaDiaria == null)
      throw new EntregaNullException("The EntregaDiaria with ID " + entregaDiariaId + " was not found");

    entregaDiaria.getEntregas().forEach(e -> e.pasarSiguienteEstado(TipoEstado.EN_TRASLADO));
  }

  @Override
  public void confirmarEntrega(Long entregaId)
  {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null)
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");

    entrega.pasarSiguienteEstado(TipoEstado.ENTREGADA);
  }

  @Override
  public void cargarFotos(Long entregaId, EntregaConfirmadaDto entregaConfirmadaDto)
  {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null)
      throw new EntregaNullException("The Entrega with ID " + entregaId + " was not found");

    entrega.agregarFotos(entregaConfirmadaDto.getFotos());
  }
}
