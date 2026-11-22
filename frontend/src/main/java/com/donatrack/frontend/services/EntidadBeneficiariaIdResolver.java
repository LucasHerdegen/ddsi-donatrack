package com.donatrack.frontend.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Resuelve el ID de usuario autenticado al ID del perfil de entidad beneficiaria (1:1, igual que Donante). */
@Component
public class EntidadBeneficiariaIdResolver {

    public Long resolver(Long idUsuario) {
        if (idUsuario == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No se pudo determinar el usuario autenticado"
            );
        }
        return idUsuario;
    }
}
