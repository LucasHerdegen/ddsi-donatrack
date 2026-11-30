package com.donatrack.frontend.dto.api.donaciones;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.List;
import java.util.Optional;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class DonacionSegmentadaQuery {

    @Builder.Default
    private Integer page = 1;

    @Builder.Default
    private Integer size = 6;

    private TipoEstadoDonacion estado;
    private Integer anio;
    private Integer mes;
    private Long donanteId;
    private Long categoriaId;
    private List<Long> subcategoriaIds;

    public MultiValueMap<String, String> toQueryParams() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        Optional.ofNullable(page).ifPresent(p -> params.add("page", String.valueOf(p)));
        Optional.ofNullable(size).ifPresent(s -> params.add("size", String.valueOf(s)));
        Optional.ofNullable(estado).ifPresent(e -> params.add("estado", e.name()));
        Optional.ofNullable(anio).ifPresent(a -> params.add("anio", String.valueOf(a)));
        Optional.ofNullable(mes).ifPresent(m -> params.add("mes", String.valueOf(m)));
        Optional.ofNullable(donanteId).ifPresent(d -> params.add("donanteId", String.valueOf(d)));
        Optional.ofNullable(categoriaId).ifPresent(c -> params.add("categoriaId", String.valueOf(c)));
        if (subcategoriaIds != null && !subcategoriaIds.isEmpty()) {
            subcategoriaIds.forEach(subId -> params.add("subcategoriaIds", String.valueOf(subId)));
        }
        return params;
    }
}
