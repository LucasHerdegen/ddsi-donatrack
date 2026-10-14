package com.donatrack.frontend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de seguridad del FRONTEND.
 *
 * Este servicio NO valida JWTs: la autenticación real ocurre en el servicio-autenticacion.
 * Aquí solo se configura el flujo OAuth2 para que Spring Security gestione el
 * code exchange con Google/GitHub y luego redirija al OAuthCallbackController.
 *
 * La sesión HTTP (HttpSession) la usa solo el frontend para guardar la SesionUsuario
 * del usuario ya autenticado (igual que el login clásico con usuario/contraseña).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
        .oauth2Login(oauth -> oauth
            // Usar nuestra página de login unificada (form + botones SSO)
            // en lugar de la que Spring Security genera automáticamente.
            .loginPage("/login")
            .redirectionEndpoint(redirection -> redirection
                .baseUri("/login/oauth2/callback/*")
            )
            .defaultSuccessUrl("/oauth2/callback/success", true)
            .failureUrl("/login?error=oauth2")
        )
        .build();
  }
}
