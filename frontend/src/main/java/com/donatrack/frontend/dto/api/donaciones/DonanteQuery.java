package com.donatrack.frontend.dto.api.donaciones;

import com.donatrack.frontend.dto.vistas.TipoDonante;
import java.util.Optional;
import java.util.function.Predicate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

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

    if (q != null && !q.isBlank()) {
      params.add("busqueda", q.trim());
    } else {
      Optional.ofNullable(nombre)
          .filter(Predicate.not(String::isBlank))
          .ifPresent(val -> params.add("nombre", val));
      Optional.ofNullable(apellido)
          .filter(Predicate.not(String::isBlank))
          .ifPresent(val -> params.add("apellido", val));
    }
    Optional.ofNullable(tipoDonante).ifPresent(t -> params.add("tipoDonante", t.name()));
    return params;
  }
}
