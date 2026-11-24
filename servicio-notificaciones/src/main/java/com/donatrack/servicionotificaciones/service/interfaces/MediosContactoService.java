package com.donatrack.servicionotificaciones.service.interfaces;

import com.donatrack.servicionotificaciones.dto.medios.GetMediosRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoRequest;
import com.donatrack.servicionotificaciones.dto.medios.MedioContactoResponse;
import java.util.List;

public interface MediosContactoService {

  MedioContactoResponse crear(MedioContactoRequest medio);

  List<MedioContactoResponse> obtener(GetMediosRequest idDonante);

  void sincronizarContactos(Long idUsuario, String email, String telefono);
}
