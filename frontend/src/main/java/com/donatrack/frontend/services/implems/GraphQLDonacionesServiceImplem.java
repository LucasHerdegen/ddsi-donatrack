package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.config.GraphQLClientConfig;
import com.donatrack.frontend.dto.api.donaciones.DonacionSegmentadaDto;
import com.donatrack.frontend.dto.vistas.DonanteDto;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.RankingNecesidadesDto;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GraphQLDonacionesServiceImplem implements GraphQLDonacionesService {

    private static final Logger log = LoggerFactory.getLogger(GraphQLDonacionesServiceImplem.class);

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public GraphQLDonacionesServiceImplem(WebClient graphQLWebClient, ObjectMapper objectMapper) {
        this.webClient = graphQLWebClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public Page<DonacionSegmentadaDto> obtenerDonacionesSegmentadas(
            String estado,
            Long donanteId,
            Integer anio,
            Integer mes,
            Long categoriaId,
            List<Long> subcategoriaIds,
            Integer page,
            Integer size
    ) {
        int pageValue = (page != null && page >= 1) ? page : 1;
        int sizeValue = (size != null && size > 0) ? size : 10;

        String query = """
                query DonacionesSegmentadas($estado: TipoEstadoDonacion, $donanteId: ID, $anio: Int,
                                           $mes: Int, $categoriaId: ID, $subcategoriaIds: [ID],
                                           $page: Int, $size: Int) {
                    donacionesSegmentadas(
                        estado: $estado, donanteId: $donanteId, anio: $anio, mes: $mes,
                        categoriaId: $categoriaId, subcategoriaIds: $subcategoriaIds,
                        page: $page, size: $size
                    ) {
                        content {
                            id, descripcion, estado, fotos, cantidadItems, fechaIngreso, justificacion
                            bienes { descripcion, foto, magnitud, cantidad, perecedero, esNuevo, fechaVencimiento,
                                subcategoria { id, nombre, categoria { id, nombre } } }
                            entidadBeneficiaria { id, razonSocial, ubicacion { latitud, longitud, barrio } }
                            historialEstados { nombre, fecha }
                            subcategoria { id, nombre, categoria { id, nombre } }
                        }
                        totalElements, totalPages, number, size
                    }
                }
                """;

        Map<String, Object> variables = buildDonacionesVariables(estado, donanteId, anio, mes,
                categoriaId, subcategoriaIds, pageValue, sizeValue);

        Map<String, Object> response = executeQuery(query, variables);
        if (response == null || response.get("donacionesSegmentadas") == null) {
            return new PageImpl<>(Collections.emptyList(), PageRequest.of(pageValue - 1, sizeValue), 0);
        }

        Map<String, Object> pageData = (Map<String, Object>) response.get("donacionesSegmentadas");
        List<DonacionSegmentadaDto> content = mapToList(
                (List<Map<String, Object>>) pageData.get("content"), DonacionSegmentadaDto.class);
        long totalElements = ((Number) pageData.getOrDefault("totalElements", 0)).longValue();

        return new PageImpl<>(content, PageRequest.of(pageValue - 1, sizeValue), totalElements);
    }

    @Override
    public Page<DonanteDto> obtenerDonantes(
            String busqueda,
            String nombre,
            String apellido,
            String tipoDonante,
            Integer page,
            Integer size
    ) {
        int pageValue = (page != null && page >= 1) ? page : 1;
        int sizeValue = (size != null && size > 0) ? size : 10;

        String query = """
                query Donantes($busqueda: String, $nombre: String, $apellido: String,
                               $tipoDonante: TipoDonante, $page: Int, $size: Int) {
                    donantes(busqueda: $busqueda, nombre: $nombre, apellido: $apellido,
                             tipoDonante: $tipoDonante, page: $page, size: $size) {
                        content {
                            id, nombre, apellido, fechaNacimiento, documento, genero, tipoDonante,
                            razonSocial, rubro, ubicacion { latitud, longitud, barrio }
                        }
                        totalElements, totalPages, number, size
                    }
                }
                """;

        Map<String, Object> variables = new HashMap<>();
        if (busqueda != null && !busqueda.isBlank()) {
            variables.put("busqueda", busqueda);
        }
        if (nombre != null) {
            variables.put("nombre", nombre);
        }
        if (apellido != null) {
            variables.put("apellido", apellido);
        }
        if (tipoDonante != null) {
            variables.put("tipoDonante", tipoDonante);
        }
        variables.put("page", pageValue);
        variables.put("size", sizeValue);

        Map<String, Object> response = executeQuery(query, variables);
        if (response == null || response.get("donantes") == null) {
            return new PageImpl<>(Collections.emptyList(), PageRequest.of(pageValue - 1, sizeValue), 0);
        }

        Map<String, Object> pageData = (Map<String, Object>) response.get("donantes");
        List<DonanteDto> content = mapToList(
                (List<Map<String, Object>>) pageData.get("content"), DonanteDto.class);
        long totalElements = ((Number) pageData.getOrDefault("totalElements", 0)).longValue();

        return new PageImpl<>(content, PageRequest.of(pageValue - 1, sizeValue), totalElements);
    }

    @Override
    public DonanteDto obtenerDonantePorId(Long id) {
        if (id == null) {
            return null;
        }

        String query = """
                query Donante($id: ID!) {
                    donante(id: $id) {
                        id, nombre, apellido, fechaNacimiento, documento, genero, tipoDonante,
                        razonSocial, rubro, ubicacion { latitud, longitud, barrio }
                    }
                }
                """;

        Map<String, Object> variables = Map.of("id", id);

        Map<String, Object> response = executeQuery(query, variables);
        if (response == null || !response.containsKey("donante") || response.get("donante") == null) {
            return null;
        }
        return objectMapper.convertValue(response.get("donante"), DonanteDto.class);
    }

    @Override
    public List<NecesidadDto> obtenerNecesidadesPorEntidad(
            Long entidadId,
            Boolean esUrgente,
            Boolean esRecurrente
    ) {
        if (entidadId == null) {
            return Collections.emptyList();
        }

        String query = """
                query NecesidadesPorEntidad($entidadId: ID!, $esUrgente: Boolean, $esRecurrente: Boolean) {
                    necesidadesPorEntidad(entidadId: $entidadId, esUrgente: $esUrgente,
                                         esRecurrente: $esRecurrente) {
                        id, nombre, descripcion, motivo, cantidadSolicitada, cantidadRecibida,
                        cantidadRestante, cantidadEnCamino, porcentajeCobertura, esUrgente, esRecurrente, fechaCreacion,
                        periodicidad, fechaInicioPeriodo, fechaFinPeriodo, fechaProximoPeriodo,
                        fechaLimite, periodosRenovados, estaSatisfecha, estaCerrada,
                        subCategoria { id, nombre, unidadMedida, categoria { id, nombre } }
                    }
                }
                """;

        Map<String, Object> variables = new HashMap<>();
        variables.put("entidadId", entidadId);
        if (esUrgente != null) {
            variables.put("esUrgente", esUrgente);
        }
        if (esRecurrente != null) {
            variables.put("esRecurrente", esRecurrente);
        }

        Map<String, Object> response = executeQuery(query, variables);
        if (response == null || !response.containsKey("necesidadesPorEntidad")) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> rawData = (List<Map<String, Object>>) response.get("necesidadesPorEntidad");
        return mapToList(rawData, NecesidadDto.class);
    }

    @Override
    public List<RankingNecesidadesDto> obtenerRankingsPorDonacion(Long donacionId) {
        if (donacionId == null) {
            return Collections.emptyList();
        }

        String query = """
                query RankingsPorDonacion($donacionId: ID!) {
                    rankingsPorDonacion(donacionId: $donacionId) {
                        id, tipoAlgoritmo, nombreAlgoritmo, descripcionAlgoritmo, fechaCalculo
                        donacion {
                            id, descripcion, estado, cantidadItems, fechaIngreso,
                            subcategoria { id, nombre, unidadMedida, categoria { id, nombre } }
                        }
                        necesidades {
                            id, nombre, descripcion, motivo, cantidadSolicitada, cantidadRecibida,
                            cantidadRestante, cantidadEnCamino, porcentajeCobertura, esUrgente, esRecurrente, fechaCreacion,
                            periodicidad, fechaInicioPeriodo, fechaFinPeriodo, fechaProximoPeriodo,
                            fechaLimite, periodosRenovados, estaSatisfecha, estaCerrada,
                            entidadBeneficiariaId, entidadBeneficiariaNombre, posicion, puntaje,
                            detallePuntaje, enConsenso,
                            subCategoria { id, nombre, unidadMedida, categoria { id, nombre } }
                        }
                    }
                }
                """;

        Map<String, Object> variables = Map.of("donacionId", donacionId);

        Map<String, Object> response = executeQuery(query, variables);
        if (response == null || !response.containsKey("rankingsPorDonacion")) {
            return Collections.emptyList();
        }
        List<Map<String, Object>> rawData = (List<Map<String, Object>>) response.get("rankingsPorDonacion");
        return mapToList(rawData, RankingNecesidadesDto.class);
    }

    // ─── Helpers ───

    private Map<String, Object> buildDonacionesVariables(
            String estado, Long donanteId, Integer anio, Integer mes,
            Long categoriaId, List<Long> subcategoriaIds, int page, int size) {

        Map<String, Object> variables = new HashMap<>();
        if (estado != null) variables.put("estado", estado);
        if (donanteId != null) variables.put("donanteId", donanteId);
        if (anio != null) variables.put("anio", anio);
        if (mes != null) variables.put("mes", mes);
        if (categoriaId != null) variables.put("categoriaId", categoriaId);
        if (subcategoriaIds != null && !subcategoriaIds.isEmpty()) variables.put("subcategoriaIds", subcategoriaIds);
        variables.put("page", page);
        variables.put("size", size);
        return variables;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> executeQuery(String query, Map<String, Object> variables) {
        GraphQLClientConfig.GraphQLRequest request = new GraphQLClientConfig.GraphQLRequest(query, variables);
        GraphQLClientConfig.GraphQLResponse response = webClient.post()
                .uri("/graphql")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GraphQLClientConfig.GraphQLResponse.class)
                .block();

        if (response == null) {
            return Collections.emptyMap();
        }
        if (response.errors() != null) {
            log.warn("Errores devueltos por GraphQL: {}", response.errors());
        }
        if (response.data() instanceof Map) {
            return (Map<String, Object>) response.data();
        }
        return Collections.emptyMap();
    }

    private <T> List<T> mapToList(List<Map<String, Object>> rawData, Class<T> type) {
        if (rawData == null || rawData.isEmpty()) {
            return Collections.emptyList();
        }
        return rawData.stream()
                .map(item -> objectMapper.convertValue(item, type))
                .toList();
    }
}
