package com.donatrack.servicioautenticacion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ServicioAutenticacionApplication
{
  public static void main(String[] args)
  {
    SpringApplication.run(ServicioAutenticacionApplication.class, args);
  }
}
