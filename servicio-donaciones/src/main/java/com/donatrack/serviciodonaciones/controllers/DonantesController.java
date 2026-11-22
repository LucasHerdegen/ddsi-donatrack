package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonanteQuery;
import com.donatrack.serviciodonaciones.security.JwtUser;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.security.SoloAdmin;
import com.donatrack.serviciodonaciones.services.DonanteService;
import com.donatrack.serviciodonaciones.validations.ValidCsvFile;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/donantes")
@Validated
public class DonantesController {
  private final DonanteService donanteService;

  @SoloAdmin
  @GetMapping
  public ResponseEntity<Page<DonanteDto>> getDonantes(
      @JwtUser JwtUserDto user,
      @ModelAttribute DonanteQuery query) {
    var donantes = this.donanteService.getDonantes(query);
    return ResponseEntity.ok(donantes);
  }

  @SoloAdmin
  @GetMapping("/{id}")
  public ResponseEntity<DonanteDto> getDonantePorId(@PathVariable Long id) {
    var donante = this.donanteService.getDonante(id);
    return ResponseEntity.ok(donante);
  }

  @GetMapping("/me")
  public ResponseEntity<DonanteDto> getDonante(@JwtUser JwtUserDto user) {
    var donante = this.donanteService.getDonante(user.getId());
    return ResponseEntity.ok(donante);
  }

  @PutMapping("/me")
  public ResponseEntity<DonanteDto> updateDonante(
      @JwtUser JwtUserDto user,
      @RequestBody DonantePostDto donantePostDto) {
    var donante = this.donanteService.updateDonante(user.getId(), donantePostDto);
    return ResponseEntity.ok(donante);
  }

  @SoloAdmin
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteDonante(@PathVariable Long id) {
    this.donanteService.deleteDonante(id);

    return ResponseEntity.noContent().build();
  }

  @SoloAdmin
  @PostMapping("/csv")
  public ResponseEntity<Void> importarCsv(
      @ValidCsvFile @RequestParam("file") MultipartFile file) throws IOException {
    byte[] contenido = file.getBytes();
    this.donanteService.validarCsv(contenido);
    this.donanteService.importarDonantesCsv(contenido);
    return ResponseEntity.accepted().build();
  }
}
