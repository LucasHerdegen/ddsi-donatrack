package com.donatrack.serviciodonaciones.validations;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;

public class CsvFileValidator implements ConstraintValidator<ValidCsvFile, MultipartFile>
{
  @Override
  public boolean isValid(MultipartFile file, ConstraintValidatorContext context)
  {
    if (file == null || file.isEmpty())
      return false;

    String filename = file.getOriginalFilename();
    return filename != null && filename.toLowerCase(Locale.ROOT).endsWith(".csv");
  }
}
