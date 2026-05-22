package com.donatrack.servicioincentivos.services.implem;

import com.donatrack.servicioincentivos.dto.CategoriaDonanteResponse;
import com.donatrack.servicioincentivos.dto.DonanteParaRankingResponse;
import com.donatrack.servicioincentivos.dto.InsigniaVisibilidadRequest;
import com.donatrack.servicioincentivos.exceptions.DonanteNotFoundException;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.services.DonanteService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DonanteServiceImplem implements DonanteService {

  private final DonanteRepository donanteRepository;

  @Override
  public void actualizarVisibilidadInsignias(Long id, InsigniaVisibilidadRequest request) {
    var donante = donanteRepository.getDonante(id);

    if (donante == null) {
      throw new DonanteNotFoundException(id);
    }

    donante.actualizarVisibilidadInsignias(request.visible());
  }

  @Override
  public List<DonanteParaRankingResponse> getDonantesParaRanking() {
    return donanteRepository.getAllDonantes().stream()
        .map(d -> new DonanteParaRankingResponse(d.getId(), d.getNombre(), d.getMisionesCompletadas()))
        .toList();
  }

  @Override
  public CategoriaDonanteResponse getCategoria(Long id) {
    var donante = donanteRepository.getDonante(id);

    if(donante == null) {
      throw new DonanteNotFoundException(id);
    }

    return new CategoriaDonanteResponse(donante.getCategoria().getNombre());
  }
}
