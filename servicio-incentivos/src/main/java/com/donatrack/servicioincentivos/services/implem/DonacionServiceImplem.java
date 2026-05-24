package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.domain.donacion.Categoria;
import com.donatrack.servicioincentivos.domain.donacion.Donacion;
import com.donatrack.servicioincentivos.domain.donacion.EstadoDonacion;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionResponse;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.services.DonacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DonacionServiceImplem implements DonacionService {

  private final DonanteRepository donanteRepository;

  @Override
  public DonacionResponse procesarEventoDonacion(DonacionEventoRequest request) {
    var donante = donanteRepository.getDonante(request.donanteId());

    if (donante == null) {
      throw new DonanteNotFoundException(request.donanteId());
    }

    Donacion donacion = new Donacion(
        request.donacionId(),
        null,
        new Categoria(request.categoriaBienes()),
        EstadoDonacion.EN_DEPOSITO,
        request.fecha(),
        request.cantidadItems()
    );

    donante.nuevaDonacion(donacion);

    return new DonacionResponse(
        donacion.getId(),
        donacion.getEntidadBeneficiaria(),
        donacion.getCategoria().getNombre(),
        donacion.getEstado().name(),
        donacion.getFecha(),
        donacion.getCantidadItems()
    );
  }

  @Override
  public void procesarDonacionEntregada(Long donacionId, DonacionEntregadaRequest request) {
    var donante = donanteRepository.getDonante(request.donanteId());

    if (donante == null) {
      throw new DonanteNotFoundException(request.donanteId());
    }

    donante.donacionEntregada(donacionId, request.entidadBeneficiaria());
  }
}
