package com.donatrack.servicionotificaciones.service.impl;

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
import com.donatrack.servicionotificaciones.service.interfaces.MediosContactoService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class MediosContactoServiceImpl implements MediosContactoService {

  private final UsuarioRepository usuarioRepository;
  private final MedioDeContactoJpaRepository medioDeContactoRepository;

  public MediosContactoServiceImpl(
      UsuarioRepository usuarioRepository,
      MedioDeContactoJpaRepository medioDeContactoRepository) {
    this.usuarioRepository = usuarioRepository;
    this.medioDeContactoRepository = medioDeContactoRepository;
  }

  @Override
  @Transactional
  public MedioContactoResponse crear(MedioContactoRequest medioEntrante) {
    var optionaUsuarios =
        this.usuarioRepository.findById(TipoUser.DONANTE, medioEntrante.idUsuario());

    Usuario usuario = optionaUsuarios.orElseGet(() -> {
      Usuario nuevo = new Usuario();
      nuevo.setId(medioEntrante.idUsuario());
      return this.usuarioRepository.save(nuevo);
    });

    if (usuario.getMediosUtilizados() == null) {
      usuario.setMediosUtilizados(new ArrayList<>());
    }

    for (MedioDeContacto existente : usuario.getMediosUtilizados()) {
      if (existente.getTipo() == medioEntrante.tipo()
          && existente.getMedio() != null
          && existente.getMedio().equalsIgnoreCase(medioEntrante.medio())) {
        return new MedioContactoResponse(
            existente.getMedio(), existente.getTipo(), existente.isPredeterminado());
      }
    }

    boolean predeterminado = medioEntrante.predeterminado()
        && usuario.getMediosUtilizados().stream().noneMatch(MedioDeContacto::isPredeterminado);

    MedioDeContacto medio = new MedioDeContacto(
        medioEntrante.medio(), medioEntrante.tipo(), predeterminado);
    medio.setUsuarioCreador(usuario);
    MedioDeContacto guardado = this.medioDeContactoRepository.save(medio);

    usuario.getMediosUtilizados().add(guardado);
    usuario.getGestorContactos().agregarMedioDeContacto(guardado);

    this.usuarioRepository.save(usuario);

    return new MedioContactoResponse(
        guardado.getMedio(), guardado.getTipo(), guardado.isPredeterminado());
  }

  @Override
  public List<MedioContactoResponse> obtener(GetMediosRequest usuarioEntrante) {
    Usuario usuario = this.usuarioRepository.findById(TipoUser.DONANTE, usuarioEntrante.idUsuario())
        .orElseThrow(
            () -> new UsuarioNullException(
                "No se encontro al usuario con ID " + usuarioEntrante.idUsuario()));

    List<MedioDeContacto> contactoResponses = usuario.getGestorContactos().obtenerContactos();

    return contactoResponses.stream()
        .map(c -> new MedioContactoResponse(c.getMedio(), c.getTipo(), c.isPredeterminado()))
        .toList();
  }

  @Override
  @Transactional
  public void sincronizarContactos(Long idUsuario, String email, String telefono) {
    if (idUsuario == null) {
      return;
    }
    boolean tieneEmail = email != null && !email.isBlank();
    boolean tieneTelefono = telefono != null && !telefono.isBlank();
    if (!tieneEmail && !tieneTelefono) {
      return;
    }

    Usuario usuario = this.usuarioRepository.findById(TipoUser.DONANTE, idUsuario)
        .orElseGet(() -> {
          Usuario nuevo = new Usuario();
          nuevo.setId(idUsuario);
          return this.usuarioRepository.save(nuevo);
        });

    if (usuario.getMediosUtilizados() == null) {
      usuario.setMediosUtilizados(new ArrayList<>());
    }

    boolean modificado = false;
    if (tieneEmail) {
      modificado |= upsertMedioPorTipo(usuario, TipoContacto.EMAIL, email.trim(), true);
    }
    if (tieneTelefono) {
      modificado |= upsertMedioPorTipo(usuario, TipoContacto.WHATSAPP, telefono.trim(), false);
    }

    if (modificado) {
      this.usuarioRepository.save(usuario);
    }
  }

  private boolean upsertMedioPorTipo(
      Usuario usuario, TipoContacto tipo, String valor, boolean predeterminadoSiNuevo) {
    for (MedioDeContacto existente : usuario.getMediosUtilizados()) {
      if (existente.getTipo() == tipo) {
        if (existente.getMedio() != null && existente.getMedio().equalsIgnoreCase(valor)) {
          return false;
        }
        existente.setMedio(valor);
        this.medioDeContactoRepository.save(existente);
        return true;
      }
    }

    boolean predeterminado = predeterminadoSiNuevo
        && usuario.getMediosUtilizados().stream().noneMatch(MedioDeContacto::isPredeterminado);
    MedioDeContacto nuevo = new MedioDeContacto(valor, tipo, predeterminado);
    nuevo.setUsuarioCreador(usuario);
    MedioDeContacto guardado = this.medioDeContactoRepository.save(nuevo);
    usuario.getMediosUtilizados().add(guardado);
    usuario.getGestorContactos().agregarMedioDeContacto(guardado);
    return true;
  }
}
