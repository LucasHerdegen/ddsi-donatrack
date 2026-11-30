package com.donatrack.frontend.dto.api.logistica;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Optional;
import java.util.function.Predicate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CamionQuery {

    @Builder.Default
    private Integer page = 1;

    @Builder.Default
    private Integer size = 6;

    private String patente;

    public MultiValueMap<String, String> toQueryParams() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        int p = (page != null && page > 0) ? page : 1;
        int s = (size != null && size > 0) ? size : 6;
        params.add("page", String.valueOf(p));
        params.add("size", String.valueOf(s));
        Optional.ofNullable(patente).filter(Predicate.not(String::isBlank)).ifPresent(val -> params.add("patente", val.trim()));
        return params;
    }
}
