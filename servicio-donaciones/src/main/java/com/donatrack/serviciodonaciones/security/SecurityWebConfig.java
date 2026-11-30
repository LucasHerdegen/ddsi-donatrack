package com.donatrack.serviciodonaciones.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class SecurityWebConfig implements WebMvcConfigurer
{

  @Bean
  public JwtUtils jwtUtils() {
    return new JwtUtils();
  }

  @Bean
  public JwtUserArgumentResolver jwtUserArgumentResolver() {
    return new JwtUserArgumentResolver();
  }

  @Bean
  public AdminAuthorizationInterceptor adminAuthorizationInterceptor() {
    return new AdminAuthorizationInterceptor();
  }

  @Bean
  public JwtAuthenticationFilter jwtAuthenticationFilter(
      JwtUtils jwtUtils,
      @Value("${jwt.excluded-paths:/v3/api-docs,/swagger-ui,/actuator,/graphiql}")
      String[] excludedPaths) {
    return new JwtAuthenticationFilter(jwtUtils, excludedPaths);
  }

  @Override
  public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers)
  {
    resolvers.add(jwtUserArgumentResolver());
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(adminAuthorizationInterceptor());
  }
}
