package com.donatrack.servicionotificaciones.services;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.medios.GetMediosRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoResponse;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.MedioDeContactoJpaRepository;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.impl.MediosContactoServiceImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MedioContactoServiceTest {

  @Mock
  private UsuarioRepository usuarioRepository;

  @Mock
  private MedioDeContactoJpaRepository medioDeContactoRepository;

  @InjectMocks
  private MediosContactoServiceImpl mediosContactoService;

  @Test
  @DisplayName("create() con usuario existente devuelve medio creado")
  void createMedioContacto() {
    Long idUsuario = 0L;
    final String medio = "14883080123";
    final TipoContacto tipoContacto = TipoContacto.TELEFONO;
    final boolean predeterminado = false;

    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);

    Mockito.when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario))
        .thenReturn(Optional.of(usuario));
    Mockito.when(this.medioDeContactoRepository.save(Mockito.any(MedioDeContacto.class)))
        .thenAnswer(i -> i.getArgument(0));

    MedioContactoRequest medioContactoRequest =
        new MedioContactoRequest(idUsuario, medio, tipoContacto, predeterminado);
    MedioContactoResponse medioResponse = this.mediosContactoService.crear(medioContactoRequest);

    Mockito.verify(this.usuarioRepository).findById(TipoUser.DONANTE, idUsuario);
    Mockito.verify(this.usuarioRepository).save(usuario);

    Assertions.assertEquals(medio, medioResponse.medio());
    Assertions.assertEquals(tipoContacto, medioResponse.tipo());
    Assertions.assertEquals(predeterminado, medioResponse.predeterminado());
  }

  @Test
  @DisplayName("create() con usuario no existente crea nuevo usuario y medio")
  void createMedioContactoSinUsuario() {
    Long idUsuario = 0L;
    String medio = "14883080123";
    TipoContacto tipoContacto = TipoContacto.TELEFONO;
    boolean predeterminado = false;

    Mockito.when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario))
        .thenReturn(Optional.empty());
    Mockito.when(this.usuarioRepository.save(Mockito.any(Usuario.class)))
        .thenAnswer(i -> i.getArgument(0));
    Mockito.when(this.medioDeContactoRepository.save(Mockito.any(MedioDeContacto.class)))
        .thenAnswer(i -> i.getArgument(0));

    MedioContactoRequest medioContactoRequest =
        new MedioContactoRequest(idUsuario, medio, tipoContacto, predeterminado);
    MedioContactoResponse medioResponse = this.mediosContactoService.crear(medioContactoRequest);

    Mockito.verify(this.usuarioRepository).findById(TipoUser.DONANTE, idUsuario);
    Mockito.verify(this.usuarioRepository, Mockito.atLeastOnce()).save(Mockito.any(Usuario.class));

    Assertions.assertEquals(medio, medioResponse.medio());
    Assertions.assertEquals(tipoContacto, medioResponse.tipo());
    Assertions.assertEquals(predeterminado, medioResponse.predeterminado());
  }

  @Test
  @DisplayName("obtener() con usuario existente devuelve lista de medios mapeados")
  void obtenerMediosContactoExitoso() {
    Long idUsuario = 5501L;

    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);

    MedioDeContacto telefono = new MedioDeContacto("1144889900", TipoContacto.TELEFONO, true);
    MedioDeContacto email = new MedioDeContacto(
        "contacto@donatrack.org", TipoContacto.EMAIL, false);

    usuario.getGestorContactos().agregarMedioDeContacto(telefono);
    usuario.getGestorContactos().agregarMedioDeContacto(email);

    Mockito.when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario))
        .thenReturn(Optional.of(usuario));

    GetMediosRequest getMediosRequest = new GetMediosRequest(idUsuario);
    List<MedioContactoResponse> responses = this.mediosContactoService.obtener(getMediosRequest);

    Mockito.verify(this.usuarioRepository).findById(TipoUser.DONANTE, idUsuario);

    Assertions.assertEquals(2, responses.size());
    Assertions.assertEquals("1144889900", responses.get(0).medio());
    Assertions.assertEquals(TipoContacto.TELEFONO, responses.get(0).tipo());
    Assertions.assertTrue(responses.get(0).predeterminado());

    Assertions.assertEquals("contacto@donatrack.org", responses.get(1).medio());
    Assertions.assertEquals(TipoContacto.EMAIL, responses.get(1).tipo());
    Assertions.assertFalse(responses.get(1).predeterminado());
  }

  @Test
  @DisplayName("obtener() con usuario inexistente lanza excepcion UsuarioNullException")
  void obtenerMediosContactoUsuarioInexistente() {
    Long idUsuario = 9999L;
    GetMediosRequest getMediosRequest = new GetMediosRequest(idUsuario);

    Mockito.when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario))
        .thenReturn(Optional.empty());

    Assertions.assertThrows(UsuarioNullException.class, () -> {
      this.mediosContactoService.obtener(getMediosRequest);
    });

    Mockito.verify(this.usuarioRepository).findById(TipoUser.DONANTE, idUsuario);
  }

  @Test
  @DisplayName("sincronizarContactos actualiza teléfono existente sin duplicar")
  void sincronizarContactosActualizaExistenteSinDuplicar() {
    Long idUsuario = 37L;
    Usuario usuario = new Usuario();
    usuario.setId(idUsuario);
    MedioDeContacto email = new MedioDeContacto("martina@example.com", TipoContacto.EMAIL, true);
    MedioDeContacto wa = new MedioDeContacto("+54 11 5555-0103", TipoContacto.WHATSAPP, false);
    usuario.getMediosUtilizados().add(email);
    usuario.getMediosUtilizados().add(wa);
    usuario.getGestorContactos().agregarMedioDeContacto(email);
    usuario.getGestorContactos().agregarMedioDeContacto(wa);

    Mockito.when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario))
        .thenReturn(Optional.of(usuario));
    Mockito.when(this.medioDeContactoRepository.save(Mockito.any(MedioDeContacto.class)))
        .thenAnswer(i -> i.getArgument(0));

    this.mediosContactoService.sincronizarContactos(
        idUsuario, "martina@example.com", "+54 11 5555-0199");

    Mockito.verify(this.medioDeContactoRepository).save(wa);
    Mockito.verify(this.usuarioRepository).save(usuario);
    Assertions.assertEquals(2, usuario.getMediosUtilizados().size());
    Assertions.assertEquals("+54 11 5555-0199", wa.getMedio());
    Assertions.assertTrue(email.isPredeterminado());
    Assertions.assertFalse(wa.isPredeterminado());
  }

  @Test
  @DisplayName("sincronizarContactos con usuario nuevo persiste usuario y medio en repositories")
  void sincronizarContactos_NuevoUsuario_CreaMedioPersistido() {
    Long idUsuario = 42L;
    Mockito.when(this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario))
        .thenReturn(Optional.empty());
    Mockito.when(this.usuarioRepository.save(Mockito.any(Usuario.class)))
        .thenAnswer(i -> i.getArgument(0));
    Mockito.when(this.medioDeContactoRepository.save(Mockito.any(MedioDeContacto.class)))
        .thenAnswer(i -> i.getArgument(0));

    this.mediosContactoService.sincronizarContactos(
        idUsuario, "donante42@utn.edu.ar", null);

    Mockito.verify(this.medioDeContactoRepository)
        .save(Mockito.argThat(m -> "donante42@utn.edu.ar".equals(m.getMedio())
            && m.getTipo() == TipoContacto.EMAIL
            && m.isPredeterminado()));
    Mockito.verify(this.usuarioRepository, Mockito.atLeastOnce())
        .save(Mockito.any(Usuario.class));
  }
}
