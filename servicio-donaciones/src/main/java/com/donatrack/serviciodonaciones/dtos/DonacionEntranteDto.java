package com.donatrack.serviciodonaciones.dtos;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;

import java.time.LocalDate;
import java.util.List;

public record DonacionEntranteDto(LocalDate fechaIngreso, DonanteDto donante, String descripcion, List<Bien> bienes) {
}
