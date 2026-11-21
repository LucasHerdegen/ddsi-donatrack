package com.donatrack.serviciologistica.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SecurityWebConfig implements WebMvcConfigurer {

  private static final String DEFAULT_EXCLUDED =
      "/v3/api-docs,/swagger-ui,/actuator,/api/health,/api/hello,/api/webhook/rutas";

  @Bean
  public JwtUtils jwtUtils() {
    return new JwtUtils();
  }

  @Bean
  public AdminAuthorizationInterceptor adminAuthorizationInterceptor() {
    return new AdminAuthorizationInterceptor();
  }

  @Bean
  public JwtAuthenticationFilter jwtAuthenticationFilter(
      JwtUtils jwtUtils,
      @Value("${jwt.excluded-paths:" + DEFAULT_EXCLUDED + "}")
          String[] excludedPaths) {
    return new JwtAuthenticationFilter(jwtUtils, excludedPaths);
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(adminAuthorizationInterceptor());
  }
}
