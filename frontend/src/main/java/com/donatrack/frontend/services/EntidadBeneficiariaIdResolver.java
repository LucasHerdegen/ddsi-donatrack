package com.donatrack.frontend.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/** Resuelve el ID de usuario autenticado al ID del perfil de entidad beneficiaria. */
@Component
public class EntidadBeneficiariaIdResolver {

    // Correspondencias de usuarios ENTIDAD_BENEFICIARIA del seed-mysql.sql.
    private static final Map<Long, Long> ID_ENTIDAD_POR_ID_USUARIO = Map.of(
            17L, 1L,
            18L, 2L,
            19L, 3L,
            20L, 4L
    );

    public Long resolver(Long idUsuario) {
        Long idEntidad = ID_ENTIDAD_POR_ID_USUARIO.get(idUsuario);
        if (idEntidad == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No hay un perfil de entidad asociado al usuario " + idUsuario
            );
        }
        return idEntidad;
    }
}
