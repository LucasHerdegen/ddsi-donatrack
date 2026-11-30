package com.donatrack.servicionotificaciones.Security;

import com.donatrack.servicionotificaciones.dto.Security.JwtAuthenticationFilter;
import com.donatrack.servicionotificaciones.dto.Security.JwtUserArgumentResolver;
import com.donatrack.servicionotificaciones.dto.Security.JwtUtils;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SecurityWebConfigNot implements WebMvcConfigurer {

  private static final String DEFAULT_EXCLUDED =
      "/v3/api-docs,/swagger-ui,/actuator,/api/health,/api/notificaciones/estados";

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
  public ValidadorWebhookNotificaciones validadorWebhookNotificaciones(
      @Value("${webhooks.sendgrid.secret:dev-sendgrid-webhook-placeholder}")
          String sendgridSecret,
      @Value("${webhooks.twilio.secret:dev-twilio-webhook-placeholder}")
          String twilioSecret) {
    return new ValidadorWebhookNotificaciones(sendgridSecret, twilioSecret);
  }

  @Bean
  public JwtAuthenticationFilter jwtAuthenticationFilter(
      JwtUtils jwtUtils,
      @Value("${jwt.excluded-paths:" + DEFAULT_EXCLUDED + "}")
          String[] excludedPaths) {
    return new JwtAuthenticationFilter(jwtUtils, excludedPaths);
  }

  @Override
  public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
    resolvers.add(jwtUserArgumentResolver());
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(adminAuthorizationInterceptor());
  }
}
