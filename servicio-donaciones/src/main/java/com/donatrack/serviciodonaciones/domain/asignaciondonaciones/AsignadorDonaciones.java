package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AsignadorDonaciones
{
  private final List<AlgoritmoAsignacion> algoritmos;

  public AsignadorDonaciones(List<AlgoritmoAsignacion> algoritmos)
  {
    this.algoritmos = new ArrayList<>(algoritmos);
  }

  public List<EntidadBeneficiaria> asignar(
      DonacionSegmentada donacion,
      List<EntidadBeneficiaria> entidadesBeneficiarias
  )
  {
    List<EntidadBeneficiaria> entidades = new ArrayList<>(entidadesBeneficiarias);
    List<EntidadBeneficiaria> resultado = new ArrayList<>();

    for (AlgoritmoAsignacion algoritmo : algoritmos)
    {
      resultado.addAll(algoritmo.asignar(donacion, entidades));
    }

    List<EntidadBeneficiaria> coincidencias = resultado.stream()
        .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
        .entrySet().stream().filter(entry -> entry.getValue() > 1)
        .map(Map.Entry::getKey).toList();

    /*
      esto parece chino básico, pero básicamente lo que hace es filtrar la lista según elementos duplicados, es decir
      coincidencias en ambos algoritmos, en caso de que haya elementos me devuelve las coincidencias de ambos algoritmos
      en caso de que no haya me devuelve todos los resultados de ambos algoritmos, esto lo hago para no cargar siempre
      una lista enorme de resultados en la DB
    */

    if (!coincidencias.isEmpty())
    {
      return coincidencias;
    }

    return resultado;
  }
}
