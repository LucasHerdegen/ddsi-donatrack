package com.donatrack.servicionotificaciones.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.Notificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;


@DataJpaTest
public class NotificacionJpaRepositoryTest {

    @Autowired
    private UsuarioJpaRepository usuarioRepository;

    @Autowired
    private NotificacionJpaRepository notificacionRepository;

    @Autowired
    private MedioDeContactoJpaRepository medioRepository;

    @Test
    void guardaUnaNotificacion() {
        Usuario usuario = usuarioRepository.saveAndFlush(new Usuario());

        MedioDeContacto medio = new MedioDeContacto(
                "prueba@mail.com",
                TipoContacto.EMAIL,
                true
        );
        medio.setUsuarioCreador(usuario);

        // Necesitás inyectar también un repository de MedioDeContacto
        // para guardar `medio` antes de la notificación.

        medioRepository.saveAndFlush(medio);

        Notificacion notificacion = new Notificacion(
                "Mensaje de prueba",
                usuario,
                medio,
                "Título de prueba"
        );

        Notificacion guardada = notificacionRepository.saveAndFlush(notificacion);

        assertThat(guardada.getId()).isNotNull();
        assertThat(guardada.getMensaje()).isEqualTo("Mensaje de prueba");
        assertThat(notificacionRepository.findById(guardada.getId())).isPresent();
    }

}
