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
        Usuario usuario=this.usuarioRepo.findById(TipoUser.DONANTE, notificacion.getIdUsuario()).orElseThrow(
                () -> new UsuarioNullException("No se encontró al usuario con ID " + notificacion.getIdUsuario()
                ));
        String mensaje = "Felicidades su misión fue completada " + notificacion.getMision();
        String titulo = "Mision completada";
        this.notificador.notificar(mensaje, usuario,titulo);
    }

    @Override
    @Transactional
    public void notificarCambioCategoria(NotificacionCategoriaRequest notificacion){
        Usuario usuario=this.usuarioRepo.findById(TipoUser.DONANTE, notificacion.getIdUsuario()).orElseThrow(
                () -> new UsuarioNullException("No se encontró al usuario con ID " + notificacion.getIdUsuario()
                ));
        String mensaje = "Felicitaciones subistes a la categoria:   " + notificacion.getCategoria();
        String titulo = "Cambio de categoria";
        this.notificador.notificar(mensaje, usuario,titulo);
    }

    @Override
    @Transactional
    public void notificarInsignia(NotificacionInsignia notificacion){
        Usuario usuario=this.usuarioRepo.findById(TipoUser.DONANTE, notificacion.getIdUsuario()).orElseThrow(
                () -> new UsuarioNullException("No se encontró al usuario con ID " + notificacion.getIdUsuario()
                ));
        String mensaje = "Felicidades conseguiste una nueva insignia " + notificacion.getNombreInsignia();
        String titulo = "Nueva insignia";
        this.notificador.notificar(mensaje, usuario,titulo);
    }

}
