package com.donatrack.frontend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

  private final AdminAuthInterceptor adminAuthInterceptor;
  private final ChoferAuthInterceptor choferAuthInterceptor;
  private final EntidadAuthInterceptor entidadAuthInterceptor;
  private final RegistroPendienteInterceptor registroPendienteInterceptor;

  public WebMvcConfig(
      AdminAuthInterceptor adminAuthInterceptor,
      ChoferAuthInterceptor choferAuthInterceptor,
      EntidadAuthInterceptor entidadAuthInterceptor,
      RegistroPendienteInterceptor registroPendienteInterceptor) {
    this.adminAuthInterceptor = adminAuthInterceptor;
    this.choferAuthInterceptor = choferAuthInterceptor;
    this.entidadAuthInterceptor = entidadAuthInterceptor;
    this.registroPendienteInterceptor = registroPendienteInterceptor;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(registroPendienteInterceptor)
        .addPathPatterns("/**")
        .excludePathPatterns(
            "/css/**",
            "/js/**",
            "/images/**",
            "/webjars/**",
            "/favicon.ico",
            "/api/entregas/**"
        );

    registry.addInterceptor(adminAuthInterceptor)
        .addPathPatterns(
            "/camiones",
            "/camiones/**",
            "/admin",
            "/admin/**",
            "/donaciones/nuevo/**",
            "/donaciones",
            "/asignaciones",
            "/asignaciones/**",
            "/disponibles",
            "/disponible",
            "/donaciones/*/vencer",
            "/donaciones/**/vencer",
            "/donantes",
            "/donantes/**",
            "/rankings",
            "/rankings/**"
        )
        .excludePathPatterns("/donaciones/mapa");

    registry.addInterceptor(choferAuthInterceptor)
        .addPathPatterns("/chofer", "/chofer/**");

    registry.addInterceptor(entidadAuthInterceptor)
        .addPathPatterns("/entidad", "/entidad/**");
  }
}
