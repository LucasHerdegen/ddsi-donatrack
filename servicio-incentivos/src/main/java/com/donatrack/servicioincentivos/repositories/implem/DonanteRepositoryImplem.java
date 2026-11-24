package com.donatrack.servicioincentivos.repositories.implem;

import com.donatrack.servicioincentivos.domain.donante.Donante;
import com.donatrack.servicioincentivos.domain.mision.Mision;
import com.donatrack.servicioincentivos.repositories.DonanteJpaRepository;
import com.donatrack.servicioincentivos.repositories.DonanteRepository;
import com.donatrack.servicioincentivos.repositories.MisionJpaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class DonanteRepositoryImplem implements DonanteRepository {

  private final DonanteJpaRepository donanteJpaRepository;
  private final MisionJpaRepository misionJpaRepository;

  @Override
  public Donante getDonante(Long id) {
    if (id == null) {
      return null;
    }
    return donanteJpaRepository.findById(id).orElse(null);
  }

  @Override
  public List<Donante> getAllDonantes() {
    return donanteJpaRepository.findAll();
  }

  @Override
  public long contarDonantesConMasMisionesEnMes(int anio, int mes, long misiones) {
    return donanteJpaRepository.contarDonantesConMasMisionesEnMes(anio, mes, misiones);
  }

  @Override
  public Mision getMision(Long id) {
    if (id == null) {
      return null;
    }
    return misionJpaRepository.findById(id).orElse(null);
  }

  @Override
  public Donante getDonantePorDonacion(Long donacionId) {
    if (donacionId == null) {
      return null;
    }
    return donanteJpaRepository.findByDonacionId(donacionId).orElse(null);
  }

  @Override
  public boolean existe(Long id) {
    return id != null && donanteJpaRepository.existsById(id);
  }

  @Override
  public Donante guardar(Donante donante) {
    return donanteJpaRepository.saveAndFlush(donante);
  }
}
