package com.donatrack.servicioincentivos.converters;

import com.donatrack.servicioincentivos.domain.mision.Completitud;
import com.donatrack.servicioincentivos.domain.mision.DonacionesExitosas;
import com.donatrack.servicioincentivos.domain.mision.HabilDonador;
import com.donatrack.servicioincentivos.domain.mision.Racha;
import com.donatrack.servicioincentivos.domain.mision.TipoMision;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TipoMisionConverter implements AttributeConverter<TipoMision, String> {

  private static final Racha RACHA = new Racha();
  private static final Completitud COMPLETITUD = new Completitud();
  private static final HabilDonador HABIL_DONADOR = new HabilDonador();
  private static final DonacionesExitosas DONACIONES_EXITOSAS = new DonacionesExitosas();

  @Override
  public String convertToDatabaseColumn(TipoMision tipoMision) {
    if (tipoMision instanceof Racha) {
      return "RACHA";
    } else if (tipoMision instanceof Completitud) {
      return "COMPLETITUD";
    } else if (tipoMision instanceof HabilDonador) {
      return "HABIL_DONADOR";
    } else if (tipoMision instanceof DonacionesExitosas) {
      return "DONACIONES_EXITOSAS";
    }
    return null;
  }

  @Override
  public TipoMision convertToEntityAttribute(String dbData) {
    if ("RACHA".equals(dbData)) {
      return RACHA;
    } else if ("COMPLETITUD".equals(dbData)) {
      return COMPLETITUD;
    } else if ("HABIL_DONADOR".equals(dbData)) {
      return HABIL_DONADOR;
    } else if ("DONACIONES_EXITOSAS".equals(dbData)) {
      return DONACIONES_EXITOSAS;
    }
    return null;
  }
}
