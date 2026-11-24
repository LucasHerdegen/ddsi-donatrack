package com.donatrack.frontend.dto.api.incentivos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsigniaVisibilidadApiResponse(boolean visible) {
}
