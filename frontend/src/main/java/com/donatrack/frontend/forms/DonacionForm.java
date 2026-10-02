package com.donatrack.frontend.forms;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class DonacionForm {

    @NotNull(message = "Debe especificar el donante")
    private Long donanteId;

    @NotBlank(message = "La descripción no puede estar vacía")
    private String descripcion;

    @NotEmpty(message = "Debe incluir al menos un bien en la donación")
    @Valid
    private List<BienForm> bienes = new ArrayList<>();
}
