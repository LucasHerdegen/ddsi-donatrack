package com.donatrack.serviciodonaciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ServicioDonacionesApplication
{
  public static void main(String[] args)
  {
    SpringApplication.run(ServicioDonacionesApplication.class, args);
  }
}
