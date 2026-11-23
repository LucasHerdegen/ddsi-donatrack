package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionInsignia;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.interfaces.IncentivosService;
import com.donatrack.servicionotificaciones.service.notificadores.Notificador;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class IncentivosServiceImpl implements IncentivosService {
    private final Notificador notificador;
    private final UsuarioRepository usuarioRepo;

    public IncentivosServiceImpl(Notificador notificador,UsuarioRepository usuarioRepository) {
        this.notificador = notificador;
        this.usuarioRepo= usuarioRepository;
    }


    @Override
    @Transactional
    public void notificarMisionCumplida(NotificacionMisionRequest notificacion){
        Usuario usuario = obtenerOCrearDonante(notificacion.getIdUsuario());
        String mensaje = "Felicidades su misión fue completada " + notificacion.getMision();
        String titulo = "Misión completada";
        this.notificador.notificar(mensaje, usuario, titulo);
    }

    @Override
    @Transactional
    public void notificarCambioCategoria(NotificacionCategoriaRequest notificacion){
        Usuario usuario = obtenerOCrearDonante(notificacion.getIdUsuario());
        String mensaje = "Felicitaciones subiste a la categoría: " + notificacion.getCategoria();
        String titulo = "Cambio de categoría";
        this.notificador.notificar(mensaje, usuario, titulo);
    }

    @Override
    @Transactional
    public void notificarInsignia(NotificacionInsignia notificacion){
        Usuario usuario = obtenerOCrearDonante(notificacion.getIdUsuario());
        String mensaje = "Felicidades conseguiste una nueva insignia: " + notificacion.getNombreInsignia();
        if (notificacion.getUrlPublicacion() != null && !notificacion.getUrlPublicacion().isBlank()) {
            mensaje = mensaje + "\nMirá tu publicación en Mastodon: " + notificacion.getUrlPublicacion().trim();
        }
        String titulo = "Nueva insignia";
        this.notificador.notificar(mensaje, usuario, titulo);
    }

    private Usuario obtenerOCrearDonante(Long idUsuario) {
        if (idUsuario == null) {
            throw new UsuarioNullException("El ID de usuario es obligatorio");
        }
        return this.usuarioRepo.findById(TipoUser.DONANTE, idUsuario)
                .orElseGet(() -> {
                    Usuario nuevo = new Usuario();
                    nuevo.setId(idUsuario);
                    return this.usuarioRepo.save(nuevo);
                });
    }

}
