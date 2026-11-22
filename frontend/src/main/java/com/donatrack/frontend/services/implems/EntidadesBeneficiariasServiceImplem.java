package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.NecesidadMaterialRequestDto;
import com.donatrack.frontend.dto.vistas.*;
import com.donatrack.frontend.dto.api.logistica.SeguimientoApiResponse;
import com.donatrack.frontend.services.EntidadesBeneficiariasService;
import com.donatrack.frontend.services.GraphQLDonacionesService;
import com.donatrack.frontend.services.NotificacionesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

@Service
public class EntidadesBeneficiariasServiceImplem implements EntidadesBeneficiariasService {

    private static final Logger log = LoggerFactory.getLogger(EntidadesBeneficiariasServiceImplem.class);

    private final RestClient restClient;
    private final NotificacionesService notificacionesService;
    private final GraphQLDonacionesService graphQLDonacionesService;

    public EntidadesBeneficiariasServiceImplem(
            RestClient restClient,
            NotificacionesService notificacionesService,
            GraphQLDonacionesService graphQLDonacionesService)
    {
        this.restClient = restClient;
        this.notificacionesService = notificacionesService;
        this.graphQLDonacionesService = graphQLDonacionesService;
    }

    private static final ParameterizedTypeReference<List<NecesidadDto>> TIPO_LISTA_NECESIDADES =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<DonacionesAsignadasDto>> TIPO_LISTA_DONACIONES =
            new ParameterizedTypeReference<>() {};

    @Override
    public List<NecesidadDto> obtenerNecesidades(Long id)
    {
        // 1. Intentar vía GraphQL
        try {
            List<NecesidadDto> necesidades = graphQLDonacionesService.obtenerNecesidadesPorEntidad(
                    id, null, null);
            if (necesidades != null && !necesidades.isEmpty()) {
                return necesidades;
            }
        } catch (Exception ex) {
            log.warn("No se pudieron obtener las necesidades de la entidad {} vía GraphQL, intentando REST", id, ex);
        }

        // 2. Fallback a REST
        try {
            List<NecesidadDto> necesidades = restClient.get()
                    .uri("/api/entidades-beneficiarias/{idEntidad}/necesidades", id)
                    .retrieve()
                    .body(TIPO_LISTA_NECESIDADES);
            return necesidades != null ? necesidades : List.of();
        } catch (RestClientException ex) {
            log.warn("No se pudieron obtener las necesidades de la entidad {} vía REST", id, ex);
            return List.of();
        }
    }


    @Override
    public void eliminarNecesidad(Long idNecesidad, Long idEntidad)
    {
       /* restClientDonaciones.delete()
                .uri("/api/entidades-beneficiarias/{idEntidad}/necesidades/{idNecesidad}/eliminar", idEntidad, idNecesidad)
                .retrieve()
                .toBodilessEntity();*/
    }

    @Override
    public void crearNecesidad(NecesidadMaterialRequestDto dto, Long idEntidad)
    {
        try {
            restClient.post()
                    .uri("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            log.warn("No se pudo crear la necesidad para la entidad {}", idEntidad, ex);
        }
    }

    @Override
    public List<DonacionesAsignadasDto> obtenerDonaciones(Long idEntidad)
    {
        try {
            List<DonacionesAsignadasDto> donaciones = restClient.get()
                    .uri("/api/entidades-beneficiarias/{idEntidad}/donaciones", idEntidad)
                    .retrieve()
                    .body(TIPO_LISTA_DONACIONES);
            return donaciones != null ? donaciones : List.of();
        } catch (RestClientException ex) {
            log.warn("No se pudieron obtener las donaciones asignadas de la entidad {}", idEntidad, ex);
            return List.of();
        }
    }

    @Override
    public void confirmacionDeDonacion(Long idDonacion, MultipartFile[] fotos)
    {
        try {
            List<String> ListFotos = new ArrayList<>();

            if (fotos != null) {
                for (MultipartFile foto : fotos) {
                    if (foto != null && !foto.isEmpty()) {
                        ListFotos.add(Base64.getEncoder().encodeToString(foto.getBytes()));
                    }
                }
            }

            FotosEntidadesDto dto = new FotosEntidadesDto(ListFotos);

            restClient.post()
                    .uri("/api/entregas/{idEntrega}/fotos", idDonacion)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .toBodilessEntity();
        }
        catch (IOException e)
        {
            throw new RuntimeException("Error al procesar las fotos de la donación", e);
        }
    }

    @Override
    public void editarNecesidad(NecesidadDto necesidad, Long idEntidad){

        /*restClientDonaciones.put()
                .uri("/api/entidades-beneficiarias/{idEntidad}/necesidades/editar", idEntidad)
                .body(necesidad)
                .retrieve()
                .body(NecesidadDto.class);*/
    }

    @Override
    public void aumentarCantidadNecesidad(Long idNecesidad, Long idEntidad, int nuevaCantidad)
    {
        try {
            java.util.Map<String, Integer> body = new java.util.HashMap<>();
            body.put("cantidadSolicitada", nuevaCantidad);
            restClient.patch()
                    .uri("/api/entidades-beneficiarias/{idEntidad}/necesidades/{idNecesidad}/aumentar-cantidad", idEntidad, idNecesidad)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            log.warn("No se pudo aumentar la cantidad de la necesidad {} de la entidad {}", idNecesidad, idEntidad, ex);
        }
    }

    @Override
    public List<NotificacionDto> obtenerNotificaciones(Long idEntidad)
    {
        return notificacionesService.obtenerNotificaciones(idEntidad);
    }

    @Override
    public void marcarNotificacionComoLeida(Long idNotificacion)
    {
        notificacionesService.marcarComoLeida(idNotificacion);
    }

    @Override
    public void marcarTodasNotificacionesComoLeidas(Long idEntidad)
    {
        notificacionesService.marcarTodasComoLeidas(idEntidad);
    }

    @Override
    public EntidadBeneficiariaDto obtenerEntidad(Long id)
    {
        try {
            return restClient.get()
                    .uri("/api/entidades-beneficiarias/{id}", id)
                    .retrieve()
                    .body(EntidadBeneficiariaDto.class);
        } catch (RestClientException ex) {
            log.warn("No se pudo obtener la entidad {}", id, ex);
            return null;
        }
    }

    @Override
    public List<CoordenadasDto> obternerCoordenadas(Long idEntidad)
    {
        return obtenerDonaciones(idEntidad).stream()
                .filter(donacion -> donacion.estado() != null
                        && ("EN_TRASLADO".equalsIgnoreCase(donacion.estado())
                            || "En traslado".equalsIgnoreCase(donacion.estado())))
                .map(donacion -> obtenerCoordenadas(donacion.id()))
                .filter(Objects::nonNull)
                .toList();
    }

    private CoordenadasDto obtenerCoordenadas(Long idEntrega) {
        try {
            SeguimientoApiResponse seguimiento = restClient.get()
                    .uri("/api/telemetria/seguimiento/{idEntrega}", idEntrega)
                    .retrieve()
                    .body(SeguimientoApiResponse.class);
            if (seguimiento == null) return null;
            LocalDateTime ultimaActualizacion = seguimiento.ultimaActualizacion() == null
                    ? null : LocalDateTime.parse(seguimiento.ultimaActualizacion());
            return new CoordenadasDto(
                    seguimiento.entregaId(), seguimiento.latitud(), seguimiento.longitud(),
                    seguimiento.patente(), ultimaActualizacion);
        } catch (RestClientException ex) {
            log.warn("No se pudo obtener el seguimiento de la entrega {}", idEntrega, ex);
            return null;
        }
    }


    @Override
    public Long obtenerIdSubcategoria(String nombre)
    {
        return 1509230492L;
    }

}
