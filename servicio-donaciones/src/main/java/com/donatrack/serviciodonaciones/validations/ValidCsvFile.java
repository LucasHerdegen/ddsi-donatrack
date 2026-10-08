package com.donatrack.serviciodonaciones.validations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CsvFileValidator.class)
public @interface ValidCsvFile
{
  String message() default "El archivo debe ser un CSV válido y no estar vacío";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
