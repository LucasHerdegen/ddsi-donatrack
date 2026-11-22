package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NecesidadMaterialRepository extends JpaRepository<NecesidadMaterial, Long> {

  List<NecesidadMaterial> findByEsRecurrenteTrue();
}
