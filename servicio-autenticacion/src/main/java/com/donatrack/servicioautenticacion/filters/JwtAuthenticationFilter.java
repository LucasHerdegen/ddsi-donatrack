package com.donatrack.servicioautenticacion.filters;

import com.donatrack.servicioautenticacion.services.JwtService;
import edu.umd.cs.findbugs.annotations.NonNull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter
{
  private final JwtService jwtService;
  private final UserDetailsService userDetailsService;

  @Override
  protected boolean shouldNotFilter(@NonNull HttpServletRequest request)
  {
    String path = request.getRequestURI();
    return path != null && (
        path.startsWith("/api/auth/login")
            || path.startsWith("/api/auth/register")
            || path.startsWith("/api/auth/social-login")
            || path.startsWith("/api/auth/refresh")
    );
  }

  @Override
  protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                  @NonNull FilterChain filterChain) throws ServletException, IOException
  {
    var authorizationHeader = request.getHeader("Authorization");

    if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer "))
    {
      filterChain.doFilter(request, response);
      return;
    }

    try
    {
      var token = authorizationHeader.substring(7).trim();
      var username = this.jwtService.extractUsername(token);

      if (username != null && SecurityContextHolder.getContext().getAuthentication() == null)
      {
        var usuario = this.userDetailsService.loadUserByUsername(username);

        if (this.jwtService.isTokenValid(token, usuario))
        {
          UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
              usuario, null, usuario.getAuthorities()
          );

          authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

          SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        }
      }
    } catch (RuntimeException ignored)
    {
      SecurityContextHolder.clearContext();
    }

    filterChain.doFilter(request, response);
  }
}
