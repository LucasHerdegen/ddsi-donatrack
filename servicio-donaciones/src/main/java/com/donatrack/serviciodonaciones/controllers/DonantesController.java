package com.donatrack.serviciodonaciones.controllers;

import com.donatrack.serviciodonaciones.dtos.donantes.DonanteDto;
import com.donatrack.serviciodonaciones.dtos.donantes.DonantePostDto;
import com.donatrack.serviciodonaciones.security.JwtUser;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import com.donatrack.serviciodonaciones.services.DonanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.donatrack.serviciodonaciones.validations.ValidCsvFile;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.validation.annotation.Validated;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/donantes")
@Validated
public class DonantesController
{
  private final DonanteService donanteService;

  @GetMapping
  public ResponseEntity<List<DonanteDto>> getDonantes()
  {
    var donantes = this.donanteService.getDonantes();

    return ResponseEntity.ok(donantes);
  }

  @GetMapping("/me")
  public ResponseEntity<DonanteDto> getDonante(@JwtUser JwtUserDto user)
  {
    var donante = this.donanteService.getDonante(user.getId());
    return ResponseEntity.ok(donante);
  }

  @PutMapping("/me")
  public ResponseEntity<DonanteDto> updateDonante(@JwtUser JwtUserDto user, @RequestBody DonantePostDto donantePostDto)
  {
    var donante = this.donanteService.updateDonante(user.getId(), donantePostDto);
    return ResponseEntity.ok(donante);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteDonante(@PathVariable Long id)
  {
    this.donanteService.deleteDonante(id);

    return ResponseEntity.noContent().build();
  }

  @PostMapping("/csv")
  public ResponseEntity<Void> importarCsv(@ValidCsvFile @RequestParam("file") MultipartFile file)
  {
    this.donanteService.importarDonantesCsv(file);
    return ResponseEntity.accepted().build();
  }
}
