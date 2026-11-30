package com.donatrack.servicioincentivos.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SecurityWebConfig implements WebMvcConfigurer {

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
      @Value("${jwt.excluded-paths:/v3/api-docs,/swagger-ui,/actuator,/api/health}")
          String[] excludedPaths) {
    return new JwtAuthenticationFilter(jwtUtils, excludedPaths);
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(adminAuthorizationInterceptor());
  }
}
