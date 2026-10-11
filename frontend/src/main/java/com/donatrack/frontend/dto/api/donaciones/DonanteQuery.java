package com.donatrack.frontend.dto.api.donaciones;

import com.donatrack.frontend.dto.vistas.TipoDonante;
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
public class DonanteQuery {
    @Builder.Default
    private Integer page = 1;

    @Builder.Default
    private Integer size = 6;

    private String nombre;
    private String apellido;
    private TipoDonante tipoDonante;

    public MultiValueMap<String, String> toQueryParams() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        Optional.ofNullable(page).ifPresent(p -> params.add("page", String.valueOf(p)));
        Optional.ofNullable(size).ifPresent(s -> params.add("size", String.valueOf(s)));
        Optional.ofNullable(nombre).filter(Predicate.not(String::isBlank)).ifPresent(n -> params.add("nombre", n));
        Optional.ofNullable(apellido).filter(Predicate.not(String::isBlank)).ifPresent(a -> params.add("apellido", a));
        Optional.ofNullable(tipoDonante).ifPresent(t -> params.add("tipoDonante", t.name()));
        return params;
    }
}
