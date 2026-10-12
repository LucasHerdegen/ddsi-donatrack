package com.donatrack.servicionotificaciones.dto.Security;

import com.donatrack.servicionotificaciones.dto.Security.JwtUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final List<String> excludedPaths;

    public JwtAuthenticationFilter(JwtUtils jwtUtils,
                                   @Value("${jwt.excluded-paths:/v3/api-docs,/swagger-ui,/actuator}") String[] excludedPathsArray)
    {
        this.jwtUtils = jwtUtils;
        this.excludedPaths = Arrays.asList(excludedPathsArray);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request)
    {
        String path = request.getRequestURI();
        if (excludedPaths.stream().anyMatch(path::startsWith))
            return true;
        /*
        if ("GET".equalsIgnoreCase(request.getMethod()))
            return path.startsWith("/api/donaciones/segmentadas") || path.startsWith("/api/entidades-beneficiarias");

        return false;*/
        boolean esConsultaNotificacionesPorId =
                "GET".equalsIgnoreCase(request.getMethod())
                        && path.matches("/api/notificaciones/\\d+");

        return !esConsultaNotificacionesPorId;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException
    {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer "))
        {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
            return;
        }

        String token = authHeader.substring(7);
        try
        {
            Claims claims = jwtUtils.validateAndGetClaims(token);
            request.setAttribute("jwtClaims", claims);
            request.setAttribute("jwtUserId", claims.getSubject());
            filterChain.doFilter(request, response);
        } catch (JwtException e)
        {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired JWT token");
        }
    }
}
