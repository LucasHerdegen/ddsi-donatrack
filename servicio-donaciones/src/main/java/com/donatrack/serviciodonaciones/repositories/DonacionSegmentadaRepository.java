package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DonacionSegmentadaRepository extends JpaRepository<DonacionSegmentada, Long> {

  List<TipoEstadoDonacion> ESTADOS_COMPROMETIDOS_EN_CURSO = List.of(
      TipoEstadoDonacion.ASIGNACION_REALIZADA,
      TipoEstadoDonacion.LISTA_PARA_ENTREGAR,
      TipoEstadoDonacion.EN_TRASLADO);

  List<DonacionSegmentada> findByTipoEstado(TipoEstadoDonacion tipoEstado);

  List<DonacionSegmentada> findByEntidadBeneficiariaId(Long entidadId);

  @Query("SELECT COALESCE(SUM(b.cantidad), 0L) FROM DonacionSegmentada d JOIN d.bienes b "
      + "WHERE d.necesidadMaterial.id = :necesidadId AND d.tipoEstado IN (:estadosEnCurso)")
  long sumarCantidadComprometidaPorNecesidad(
      @Param("necesidadId") Long necesidadId,
      @Param("estadosEnCurso") Collection<TipoEstadoDonacion> estadosEnCurso);

  @Query("SELECT d.necesidadMaterial.id, COALESCE(SUM(b.cantidad), 0L) "
      + "FROM DonacionSegmentada d JOIN d.bienes b "
      + "WHERE d.necesidadMaterial.id IN (:necesidadIds) "
      + "AND d.tipoEstado IN (:estadosEnCurso) "
      + "GROUP BY d.necesidadMaterial.id")
  List<Object[]> sumarCantidadesComprometidasPorNecesidades(
      @Param("necesidadIds") Collection<Long> necesidadIds,
      @Param("estadosEnCurso") Collection<TipoEstadoDonacion> estadosEnCurso);

  @Query("SELECT COUNT(d) FROM DonacionSegmentada d "
      + "WHERE d.entidadBeneficiaria.id = :entidadId AND d.fechaIngreso >= :fecha")
  int contarDonacionesUltimoTrimestre(
      @Param("entidadId") Long entidadId,
      @Param("fecha") LocalDate fecha);

  @Query("SELECT COUNT(d) FROM DonacionSegmentada d "
      + "WHERE d.entidadBeneficiaria.id = :entidadId AND d.fechaIngreso >= :fecha "
      + "AND d.tipoEstado NOT IN (:estadosExcluidos)")
  int contarDonacionesUltimoTrimestreExcluyendoEstados(
      @Param("entidadId") Long entidadId,
      @Param("fecha") LocalDate fecha,
      @Param("estadosExcluidos") Collection<TipoEstadoDonacion> estadosExcluidos);

  /**
   * Agrupa las cantidades de donaciones asignadas aún no entregadas por necesidad material.
   */
  static Map<Long, Integer> mapearCompromisosEnCamino(
      DonacionSegmentadaRepository repository,
      Collection<Long> necesidadIds) {
    if (repository == null || necesidadIds == null || necesidadIds.isEmpty()) {
      return Map.of();
    }
    List<Object[]> filas = repository.sumarCantidadesComprometidasPorNecesidades(
        necesidadIds, ESTADOS_COMPROMETIDOS_EN_CURSO);
    if (filas == null || filas.isEmpty()) {
      return Map.of();
    }
    Map<Long, Integer> mapa = new HashMap<>();
    for (Object[] fila : filas) {
      if (fila != null
          && fila.length >= 2
          && fila[0] instanceof Number idNum
          && fila[1] instanceof Number totalNum) {
        long acotado = Math.min(Integer.MAX_VALUE, Math.max(0L, totalNum.longValue()));
        mapa.put(idNum.longValue(), (int) acotado);
      }
    }
    return mapa;
  }
}
