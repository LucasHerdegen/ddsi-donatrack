package com.donatrack.frontend.dto.api.donaciones;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.List;

@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public record ComandoTransicionDto(
    ComandoTransicion accion,
    String justificacion,
    Long entidadBeneficiariaId,
    List<String> fotos
) {
    public ComandoTransicionDto {
        fotos = fotos == null ? null : List.copyOf(fotos);
    }

    public ComandoTransicionDto(ComandoTransicion accion) {
        this(accion, null, null, null);
    }
}
