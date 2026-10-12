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

    private String q;
    private String nombre;
    private String apellido;
    private TipoDonante tipoDonante;

    public void setQ(String q) {
        this.q = q;
        if (q != null && !q.isBlank()) {
            String[] partes = q.trim().split("\\s+", 2);
            this.nombre = partes[0];
            this.apellido = partes.length > 1 ? partes[1] : null;
        }
    }

    public String getQ() {
        if (q != null) {
            return q;
        }
        if (nombre != null && !nombre.isBlank()) {
            return (apellido != null && !apellido.isBlank()) ? nombre + " " + apellido : nombre;
        }
        return apellido;
    }

    public MultiValueMap<String, String> toQueryParams() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        Optional.ofNullable(page).ifPresent(p -> params.add("page", String.valueOf(p)));
        Optional.ofNullable(size).ifPresent(s -> params.add("size", String.valueOf(s)));

        String n = this.nombre;
        String a = this.apellido;

        if (q != null && !q.isBlank()) {
            String[] partes = q.trim().split("\\s+", 2);
            n = partes[0];
            a = partes.length > 1 ? partes[1] : null;
        } else if (n != null && !n.isBlank() && (a == null || a.isBlank())) {
            String[] partes = n.trim().split("\\s+", 2);
            if (partes.length > 1) {
                n = partes[0];
                a = partes[1];
            }
        }

        Optional.ofNullable(n).filter(Predicate.not(String::isBlank)).ifPresent(val -> params.add("nombre", val));
        Optional.ofNullable(a).filter(Predicate.not(String::isBlank)).ifPresent(val -> params.add("apellido", val));
        Optional.ofNullable(tipoDonante).ifPresent(t -> params.add("tipoDonante", t.name()));
        return params;
    }
}
