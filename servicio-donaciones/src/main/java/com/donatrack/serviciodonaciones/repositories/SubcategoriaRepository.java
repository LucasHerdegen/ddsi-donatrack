package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubcategoriaRepository extends JpaRepository<Subcategoria, Long>
{
  Subcategoria findByNombre(String nombre);
  java.util.List<Subcategoria> findByCategoriaId(Long categoriaId);
}
