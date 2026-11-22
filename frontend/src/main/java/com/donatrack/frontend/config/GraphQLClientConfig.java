package com.donatrack.frontend.config;

import com.donatrack.frontend.controllers.AuthController;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Configuration
public class GraphQLClientConfig {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    @Bean
    public WebClient graphQLWebClient(@Value("${api.base-url}") String baseUrl) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                .filter(ExchangeFilterFunction.ofRequestProcessor(request -> {
                    RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
                    if (attributes instanceof ServletRequestAttributes servletAttributes) {
                        HttpServletRequest servletRequest = servletAttributes.getRequest();
                        ClientRequest modified = ClientRequest.from(request)
                                .headers(headers -> {
                                    // Propagar X-Forwarded-For
                                    String forwardedHeader = "X-Forwarded-For";
                                    if (!headers.containsKey(forwardedHeader)) {
                                        String forwarded = servletRequest.getHeader(forwardedHeader);
                                        if (forwarded == null || forwarded.isBlank()) {
                                            forwarded = servletRequest.getRemoteAddr();
                                        }
                                        if (forwarded != null && !forwarded.isBlank()) {
                                            headers.add(forwardedHeader, forwarded);
                                        }
                                    }

                                    // Propagar JWT desde la sesión
                                    if (!headers.containsKey(HttpHeaders.AUTHORIZATION)) {
                                        HttpSession session = servletRequest.getSession(false);
                                        if (session != null) {
                                            Object sesionObj = session.getAttribute(AuthController.ATRIBUTO_SESION);
                                            if (sesionObj instanceof SesionUsuario sesion
                                                    && sesion.token() != null
                                                    && !sesion.token().isBlank()) {
                                                headers.setBearerAuth(sesion.token());
                                            }
                                        }
                                    }
                                })
                                .build();
                        return Mono.just(modified);
                    }
                    return Mono.just(request);
                }))
                .build();
    }

    /**
     * Envía una consulta GraphQL al endpoint /graphql y devuelve la respuesta como un mapa.
     */
    public static <T> Mono<T> executeQuery(WebClient webClient, String query, Object variables, Class<T> responseType) {
        GraphQLRequest request = new GraphQLRequest(query, variables);
        return webClient.post()
                .uri("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GraphQLResponse.class)
                .map(GraphQLResponse::data)
                .map(data -> (T) data);
    }

    /**
     * Request body para GraphQL: { "query": "...", "variables": { ... } }
     */
    public record GraphQLRequest(String query, Object variables) {
    }

    /**
     * Response body de GraphQL: { "data": { ... }, "errors": [ ... ] }
     */
    public record GraphQLResponse(Object data, Object errors) {
    }
}
