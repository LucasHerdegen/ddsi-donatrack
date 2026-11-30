package com.donatrack.serviciologistica.mappers;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.dtos.bienes.BienDto;
import com.donatrack.serviciologistica.dtos.entregas.EntregaDto;
import org.springframework.stereotype.Component;

@Component
public class EntregasMapper {
  public EntregaDto entregaToEntregaDto(Entrega entrega) {
    return EntregaDto.builder()
        .id(entrega.getId())
        .fechaEntregada(entrega.getFechaEntregada())
        .estado(entrega.getTipoEstado())
        .destino(entrega.getDestino())
        .entidadBeneficiariaId(entrega.getEntidadBeneficiariaId())
        .motivoFalla(entrega.getMotivoFalla())
        .bienes(entrega.getBienes().stream()
            .map(b -> new BienDto(b.getDescripcion(), b.getMagnitud(), b.getCantidad()))
            .toList())
        .build();
  }
}
