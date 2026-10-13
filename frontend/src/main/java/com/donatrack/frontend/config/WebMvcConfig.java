package com.donatrack.frontend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

  private final AdminAuthInterceptor adminAuthInterceptor;

  public WebMvcConfig(AdminAuthInterceptor adminAuthInterceptor) {
    this.adminAuthInterceptor = adminAuthInterceptor;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(adminAuthInterceptor)
        .addPathPatterns(
            "/camiones",
            "/camiones/**",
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
  }
}
