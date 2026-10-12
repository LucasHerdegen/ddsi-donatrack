package com.donatrack.servicionotificaciones.Security;

import com.donatrack.servicionotificaciones.dto.Security.JwtAuthenticationFilter;
import com.donatrack.servicionotificaciones.dto.Security.JwtUserArgumentResolver;
import com.donatrack.servicionotificaciones.dto.Security.JwtUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;
@Configuration
public class SecurityWebConfigNot  implements WebMvcConfigurer {

    @Bean
    public JwtUtils jwtUtils() {
        return new JwtUtils();
    }

    @Bean
    public JwtUserArgumentResolver jwtUserArgumentResolver() {
        return new JwtUserArgumentResolver();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtils jwtUtils,
                                                           @Value("${jwt.excluded-paths:/v3/api-docs,/swagger-ui,/actuator}") String[] excludedPaths) {
        return new JwtAuthenticationFilter(jwtUtils, excludedPaths);
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers)
    {
        resolvers.add(jwtUserArgumentResolver());
    }
}
