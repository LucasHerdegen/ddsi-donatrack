package com.donatrack.frontend.dto.vistas;

import java.util.List;

public record FotosEntidadesDto(
        List<String> foto
) {
    public FotosEntidadesDto {
        foto = List.copyOf(foto);
    }
}
