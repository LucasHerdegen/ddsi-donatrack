package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.security.JwtUserDto;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.NonNull;
import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlRequest;
import org.springframework.graphql.server.WebGraphQlResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import reactor.core.publisher.Mono;

/**
 * Propaga los claims JWT validados por el filtro HTTP hacia el {@code GraphQLContext}.
 */
@Component
public class GraphQlJwtContextInterceptor implements WebGraphQlInterceptor {

  private final GraphQlAuthorizationService authorizationService;

  public GraphQlJwtContextInterceptor(GraphQlAuthorizationService authorizationService) {
    this.authorizationService = authorizationService;
  }

  @Override
  @NonNull
  public Mono<WebGraphQlResponse> intercept(
      @NonNull WebGraphQlRequest request,
      @NonNull Chain chain) {
    JwtUserDto usuario = resolverUsuarioDesdeRequestHttp();
    if (usuario != null) {
      request.configureExecutionInput((executionInput, builder) ->
          builder.graphQLContext(ctx ->
              ctx.put(GraphQlAuthorizationService.CLAVE_USUARIO_CONTEXTO, usuario)).build());
    }
    return chain.next(request);
  }

  private JwtUserDto resolverUsuarioDesdeRequestHttp() {
    RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
    if (!(attrs instanceof ServletRequestAttributes servletAttrs)) {
      return null;
    }
    HttpServletRequest httpRequest = servletAttrs.getRequest();
    Object rawClaims = httpRequest.getAttribute("jwtClaims");
    if (rawClaims instanceof Claims claims) {
      return authorizationService.extraerUsuarioDeClaims(claims);
    }
    return null;
  }
}
