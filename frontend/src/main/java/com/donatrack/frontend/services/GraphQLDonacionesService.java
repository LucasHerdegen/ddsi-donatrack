package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.RankingNecesidadesDto;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Servicio para consumir las queries GraphQL de servicio-donaciones.
 * Reemplaza las llamadas REST a los endpoints:
 * - /api/donaciones/segmentadas → donacionesSegmentadas
 * - /api/donantes → donantes / donante
 * - /api/entidades-beneficiarias/{id}/necesidades → necesidadesPorEntidad
 * - /api/rankings/{id} → rankingsPorDonacion
 */
public interface GraphQLDonacionesService {

    /**
     * Consulta las donaciones segmentadas con filtros opcionales.
     * Reemplaza: GET /api/donaciones/segmentadas
     */
    Page<DonacionSegmentadaDto> obtenerDonacionesSegmentadas(
            String estado,
            Long donanteId,
            Integer anio,
            Integer mes,
            Long categoriaId,
            List<Long> subcategoriaIds,
            Integer page,
            Integer size
    );

    /**
     * Consulta los donantes con filtros opcionales.
     * Reemplaza: GET /api/donantes
     */
    default Page<DonanteDto> obtenerDonantes(
            String nombre,
            String apellido,
            String tipoDonante,
            Integer page,
            Integer size
    ) {
        return obtenerDonantes(null, nombre, apellido, tipoDonante, page, size);
    }

    /**
     * Consulta los donantes con búsqueda libre y filtros opcionales.
     * Reemplaza: GET /api/donantes
     */
    Page<DonanteDto> obtenerDonantes(
            String busqueda,
            String nombre,
            String apellido,
            String tipoDonante,
            Integer page,
            Integer size
    );

    /**
     * Consulta un donante por ID.
     * Reemplaza: GET /api/donantes/{id}
     */
    DonanteDto obtenerDonantePorId(Long id);

    /**
     * Consulta las necesidades materiales de una entidad beneficiaria.
     * Reemplaza: GET /api/entidades-beneficiarias/{id}/necesidades
     */
    List<NecesidadDto> obtenerNecesidadesPorEntidad(
            Long entidadId,
            Boolean esUrgente,
            Boolean esRecurrente
    );

    /**
     * Consulta los rankings de necesidades para una donación segmentada.
     * Reemplaza: GET /api/rankings/{id}
     */
    List<RankingNecesidadesDto> obtenerRankingsPorDonacion(Long donacionId);
}
