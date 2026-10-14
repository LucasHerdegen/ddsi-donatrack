package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.*;
import com.donatrack.frontend.dto.api.logistica.SeguimientoApiResponse;
import com.donatrack.frontend.services.EntidadesBeneficiariasService;
import com.donatrack.frontend.services.NotificacionesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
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

    private final RestClient restClientDonaciones;
    private final RestClient restClientLogistica;
    private final NotificacionesService notificacionesService;

    public EntidadesBeneficiariasServiceImplem(
            @Qualifier("restClientDonaciones") RestClient restClientDonaciones,
            @Qualifier("restClientLogistica") RestClient restClientLogistica,
            NotificacionesService notificacionesService)
    {
        this.restClientDonaciones = restClientDonaciones;
        this.restClientLogistica = restClientLogistica;
        this.notificacionesService = notificacionesService;
    }

    @Override
    public List<NecesidadDto> obtenerNecesidades(Long id)
    {
        try {
            List<NecesidadDto> necesidades = restClientDonaciones.get()
                    .uri("/api/entidades-beneficiarias/{idEntidad}/necesidades", id)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<NecesidadDto>>() {});
            return necesidades != null ? necesidades : List.of();
        } catch (RestClientException ex) {
            log.warn("No se pudieron obtener las necesidades de la entidad {}", id, ex);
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
    public void crearNecesidad(NecesidadDto necesidad, Long idEntidad)
    {
        /*restClientDonaciones.post()
                .uri("/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad)
                .body(necesidad)
                .retrieve()
                .body(NecesidadDto.class);*/
        //todo
    }

    @Override
    public List<DonacionesAsignadasDto> obtenerDonaciones(Long idEntidad)
    {
        try {
            List<DonacionesAsignadasDto> donaciones = restClientDonaciones.get()
                    .uri("/api/entidades-beneficiarias/{idEntidad}/donaciones", idEntidad)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<DonacionesAsignadasDto>>() {});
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

            restClientLogistica.post()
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
    public List<NotificacionDto> obtenerNotificaciones(Long idEntidad)
    {
        return notificacionesService.obtenerNotificaciones(idEntidad);
    }

    @Override
    public List<CoordenadasDto> obternerCoordenadas(Long idEntidad)
    {
        return obtenerDonaciones(idEntidad).stream()
                .filter(donacion -> donacion.estado() != null
                        && donacion.estado().equalsIgnoreCase("En traslado"))
                .map(donacion -> obtenerCoordenadas(donacion.id()))
                .filter(Objects::nonNull)
                .toList();
    }

    private CoordenadasDto obtenerCoordenadas(Long idEntrega) {
        try {
            SeguimientoApiResponse seguimiento = restClientLogistica.get()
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
