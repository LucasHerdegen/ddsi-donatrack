package com.donatrack.serviciodonaciones.repositories.implem;

import com.donatrack.serviciodonaciones.domain.donaciones.Categoria;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.repositories.SubcategoriaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class SubcategoriaRepositoryImplem implements SubcategoriaRepository
{
  private static final AtomicLong globalId = new AtomicLong(0L);

  private static final List<Subcategoria> subcategorias = new ArrayList<>(
      Arrays.asList(
          new Subcategoria("Fideos", new Categoria("Alimentos"), globalId.getAndIncrement()),
          new Subcategoria("Arroz", new Categoria("Alimentos"), globalId.getAndIncrement()),
          new Subcategoria("Tomates", new Categoria("Alimentos"), globalId.getAndIncrement())
      )
  );

  @Override
  public Subcategoria getSubcategoria(Long id)
  {
    return subcategorias.stream().filter(sub -> Objects.equals(sub.getId(), id)).findFirst().orElse(null);
  }

  @Override
  public Subcategoria getSubcategoria(String nombre)
  {
    return subcategorias.stream().filter(sub -> Objects.equals(sub.getNombre(), nombre)).findFirst().orElse(null);
  }
}
