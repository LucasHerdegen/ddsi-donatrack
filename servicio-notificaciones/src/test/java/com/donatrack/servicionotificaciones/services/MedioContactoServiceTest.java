package com.donatrack.servicionotificaciones.services;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.medios.GetMediosRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoResponse;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.impl.MediosContactoServiceImpl;
import com.donatrack.servicionotificaciones.service.interfaces.MediosContactoService;
import com.sun.source.tree.ModuleTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class MedioContactoServiceTest {
  @Mock
  private UsuarioRepository usuarioRepository;

  @InjectMocks
  private MediosContactoServiceImpl mediosContactoService;

  @Test
  @DisplayName("Al pasarle al metodo create() el medio de contacto junto a un usuario existente debe devolver el medio de contacto creado ")
  void createMedioContacto() throws Exception {
    Long idUsuario = 0L;
    String medio = "14883080123";
    TipoContacto tipoContacto = TipoContacto.TELEFONO;
    boolean predeterminado = false;

    MedioContactoRequest medioContactoRequest = new MedioContactoRequest(idUsuario, medio, tipoContacto, predeterminado);

    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);

    Mockito.when(this.usuarioRepository.findById(TipoUser.DONATE, idUsuario)).thenReturn(Optional.of(usuario));

    MedioContactoResponse medioResponse = this.mediosContactoService.crear(medioContactoRequest);

    Mockito.verify(this.usuarioRepository).findById(TipoUser.DONATE, idUsuario);
    Mockito.verify(this.usuarioRepository).save(usuario);


    Assertions.assertEquals(medio, medioResponse.medio());
    Assertions.assertEquals(tipoContacto, medioResponse.tipo());
    Assertions.assertEquals(predeterminado, medioResponse.predeterminado());
  }

  @Test
  @DisplayName("Al pasarle al metodo create() el medio de contacto junto a un usuario que no existe debe devolver el medio de contacto creado creando un nuevo usuario")
  void createMedioContactoSinUsuario() throws Exception {
    Long idUsuario = 0L;
    String medio = "14883080123";
    TipoContacto tipoContacto = TipoContacto.TELEFONO;
    boolean predeterminado = false;

    MedioContactoRequest medioContactoRequest = new MedioContactoRequest(idUsuario, medio, tipoContacto, predeterminado);

    Mockito.when(this.usuarioRepository.findById(TipoUser.DONATE, idUsuario)).thenReturn(Optional.empty());

    MedioContactoResponse medioResponse = this.mediosContactoService.crear(medioContactoRequest);

    Mockito.verify(this.usuarioRepository).findById(TipoUser.DONATE, idUsuario);
    Mockito.verify(this.usuarioRepository).save(Mockito.any(Usuario.class));


    Assertions.assertEquals(medio, medioResponse.medio());
    Assertions.assertEquals(tipoContacto, medioResponse.tipo());
    Assertions.assertEquals(predeterminado, medioResponse.predeterminado());
  }

  @Test
  @DisplayName("Al pasarle al metodo obtener() un usuario existente debe devolver la lista de sus medios de contacto mapeados")
  void obtenerMediosContactoExitoso() throws Exception {
    Long idUsuario = 5501L;
    GetMediosRequest getMediosRequest = new GetMediosRequest(idUsuario);

    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);

    MedioDeContacto telefono = new MedioDeContacto("1144889900", TipoContacto.TELEFONO, true);
    MedioDeContacto email = new MedioDeContacto("contacto@donatrack.org", TipoContacto.EMAIL, false);

    usuario.getGestorContactos().agregarMedioDeContacto(telefono);
    usuario.getGestorContactos().agregarMedioDeContacto(email);

    Mockito.when(this.usuarioRepository.findById(TipoUser.DONATE, idUsuario)).thenReturn(Optional.of(usuario));

    List<MedioContactoResponse> responses = this.mediosContactoService.obtener(getMediosRequest);

    Mockito.verify(this.usuarioRepository).findById(TipoUser.DONATE, idUsuario);

    Assertions.assertEquals(2, responses.size());

    Assertions.assertEquals("1144889900", responses.get(0).medio());
    Assertions.assertEquals(TipoContacto.TELEFONO, responses.get(0).tipo());
    Assertions.assertTrue(responses.get(0).predeterminado());

    Assertions.assertEquals("contacto@donatrack.org", responses.get(1).medio());
    Assertions.assertEquals(TipoContacto.EMAIL, responses.get(1).tipo());
    Assertions.assertFalse(responses.get(1).predeterminado());
  }

  @Test
  @DisplayName("Al pasarle al metodo obtener() un usuario que no existe debe lanzar una excepcion UsuarioNullException")
  void obtenerMediosContactoUsuarioInexistente() {
    Long idUsuario = 9999L;
    GetMediosRequest getMediosRequest = new GetMediosRequest(idUsuario);

    Mockito.when(this.usuarioRepository.findById(TipoUser.DONATE, idUsuario)).thenReturn(Optional.empty());

    Assertions.assertThrows(UsuarioNullException.class, () -> {
      this.mediosContactoService.obtener(getMediosRequest);
    });

    Mockito.verify(this.usuarioRepository).findById(TipoUser.DONATE, idUsuario);
  }
}
