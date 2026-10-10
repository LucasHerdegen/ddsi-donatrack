package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.*;
import com.donatrack.frontend.mocks.DatosDeEjemplo;
import com.donatrack.frontend.services.EntidadesBeneficiariasService;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Service
public class EntidadesBeneficiariasServiceImplem implements EntidadesBeneficiariasService {

    private final RestClient restClient;

    public EntidadesBeneficiariasServiceImplem()
    {
        this.restClient=RestClient.create();
    }

    @Override
    public List<NecesidadDto> obtenerNecesidades(Long id)
    {

        List<NecesidadDto> necesidades=restClient.get()
                .uri("http://localhost:8082/api/entidades-beneficiarias/{idEntidad}/necesidades",
                        id)
                .retrieve()
                .body(new ParameterizedTypeReference<List<NecesidadDto>>() {});
        return necesidades;
       /* return DatosDeEjemplo.obtenerNecesidades(id);*/
    }


    @Override
    public void eliminarNecesidad(Long idNecesidad,Long idEntidad)
    {
       /* restClient.delete()
                .uri("http://localhost:8082/api/entidades-beneficiarias/{idEntidad}/necesidades/{idNecesidad}/eliminar", idEntidad,idNecesidad)
                .retrieve()
                .toBodilessEntity();*/
    }

    @Override
    public void crearNecesidad(NecesidadDto necesidad,Long idEntidad)
    {

        restClient.post()
                .uri("http://localhost:8082/api/entidades-beneficiarias/{idEntidad}/necesidades/nueva", idEntidad,necesidad)
                .body(necesidad)
                .retrieve()
                .body(NecesidadDto.class);

    }

    @Override
    public List<DonacionesAsignadasDto> obtenerDonaciones(Long idEntidad)
    {

       List<DonacionesAsignadasDto> donaciones =restClient.get()
                .uri("http://localhost:8082/api/entidades-beneficiarias/{idEntidad}/donaciones", idEntidad)
                .retrieve()
                .body(new ParameterizedTypeReference<List<DonacionesAsignadasDto>>() {});
       return donaciones;

        /*return DatosDeEjemplo.obtenerDonacionesAsignadas(idEntidad);*/
    }

    @Override
    public void confirmacionDeDonacion(Long idDonacion, MultipartFile[] fotos)
    {
        try {
            String foto1 = null;
            String foto2 = null;

            if (fotos != null && fotos.length > 0
                    && !fotos[0].isEmpty()) {
                foto1 = Base64.getEncoder()
                        .encodeToString(fotos[0].getBytes());
            }

            if (fotos != null && fotos.length > 1
                    && !fotos[1].isEmpty()) {
                foto2 = Base64.getEncoder()
                        .encodeToString(fotos[1].getBytes());
            }

            fotosEntidadesDto dto = new fotosEntidadesDto(
                    idDonacion,
                    foto1,
                    foto2
            );


            restClient.post()
                    .uri("http://localhost:8083/api/entregas/{idEntrega}/fotos",
                            idDonacion)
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

        /*restClient.put()
                .uri("http://localhost:8082/api/entidades-beneficiarias/{idEntidad}/necesidades/editar", idEntidad,necesidad)
                .body(necesidad)
                .retrieve()
                .body(NecesidadDto.class);*/
    }

    @Override
    public List<NotificacionDto> obtenerNotificaciones(Long idEntidad)
    {
        /*List<NotificacionDto> notificaciones =restClient.get()
                .uri("http://localhost:8084/api/entidades-beneficiarias/{idEntidad}/notificaciones", idEntidad)
                .retrieve()
                .body(new ParameterizedTypeReference<List<NotificacionDto>>() {});
        return notificaciones;*/
        return DatosDeEjemplo.obtenerNotificaciones();
    }

    @Override
    public List<CoordenadasDto> obternerCoordenadas(Long idEntidad)
    {
        List<CoordenadasDto> coordenadas =restClient.get()
                .uri("http://localhost:8083/api/entregas/seguimiento/{idEntrega}", idEntidad)
                .retrieve()
                .body(new ParameterizedTypeReference<List<CoordenadasDto>>() {});
        return coordenadas;/*return DatosDeEjemplo.obtenerCoordenadas();*/
    }


    @Override
    public Long obtenerIdSubcategoria(String nombre)
    {
        /*Long id =restClient.get()
                .uri("http://localhost:8082/api/entidades-beneficiarias/idCategoria/{nombre}", nombre)
                .retrieve()
                .body(id);
        return id;*/
        return 1509230492L;
    }

}
