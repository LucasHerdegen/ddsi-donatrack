package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record FotosEntidadesDto(
        @JsonProperty("fotos")
        List<String> foto
) {
    public FotosEntidadesDto {
        foto = List.copyOf(foto);
    }
}
