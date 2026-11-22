package com.donatrack.servicionotificaciones.service.impl;

import com.donatrack.servicionotificaciones.domain.MedioDeContacto;
import com.donatrack.servicionotificaciones.domain.Usuario;
import com.donatrack.servicionotificaciones.dto.medios.GetMediosRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoResponse;
import com.donatrack.servicionotificaciones.dto.notificaciones.TipoUser;
import com.donatrack.servicionotificaciones.exceptions.UsuarioNullException;
import com.donatrack.servicionotificaciones.repositories.UsuarioRepository;
import com.donatrack.servicionotificaciones.service.interfaces.MediosContactoService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class MediosContactoServiceImpl implements MediosContactoService {
  private final UsuarioRepository usuarioRepository;

  public MediosContactoServiceImpl(UsuarioRepository usuarioRepository) {
    this.usuarioRepository = usuarioRepository;
  }

  @Override
  public MedioContactoResponse crear(MedioContactoRequest medioEntrante) {
    var optionaUsuarios = this.usuarioRepository.findById(TipoUser.DONANTE, medioEntrante.idUsuario());

    Usuario usuario = optionaUsuarios.orElseGet(Usuario::new);

    usuario.setId(medioEntrante.idUsuario());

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

    MedioDeContacto medio = new MedioDeContacto(
        medioEntrante.medio(), medioEntrante.tipo(), medioEntrante.predeterminado());
    medio.setUsuarioCreador(usuario);

    usuario.getMediosUtilizados().add(medio);
    usuario.getGestorContactos().agregarMedioDeContacto(medio);

    this.usuarioRepository.save(usuario);

    return new MedioContactoResponse(medio.getMedio(), medio.getTipo(), medio.isPredeterminado());
  }

  @Override
  public List<MedioContactoResponse> obtener(GetMediosRequest usuarioEntrante) {
    Usuario usuario = this.usuarioRepository.findById(TipoUser.DONANTE, usuarioEntrante.idUsuario()).orElseThrow(
        () -> new UsuarioNullException("No se encontro al usuario con ID " + usuarioEntrante.idUsuario()
        )
    );

    List<MedioDeContacto> contactoResponses = usuario.getGestorContactos().obtenerContactos();

    return contactoResponses.stream().map(c -> new MedioContactoResponse(c.getMedio(), c.getTipo(), c.isPredeterminado())).toList();
  }

}
