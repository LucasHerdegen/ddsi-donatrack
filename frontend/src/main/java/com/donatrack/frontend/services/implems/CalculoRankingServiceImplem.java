package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.CalculoRankingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Map;

@Service
public class CalculoRankingServiceImplem implements CalculoRankingService {

    private static final Duration ESPERA_PARA_CONECTAR = Duration.ofSeconds(2);
    private static final Duration ESPERA_PARA_RESPONDER = Duration.ofSeconds(20);

    private final RestClient restClient;
    private final String rutaWebhook;

    public CalculoRankingServiceImplem(
            @Value("${n8n.base-url}") String n8nBaseUrl,
            @Value("${n8n.webhooks.ranking:/webhook/ranking-mensual}") String rutaWebhook) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(ESPERA_PARA_CONECTAR);
        requestFactory.setReadTimeout(ESPERA_PARA_RESPONDER);
        this.restClient = RestClient.builder()
            .baseUrl(n8nBaseUrl)
            .requestFactory(requestFactory)
            .build();
        this.rutaWebhook = rutaWebhook;
    }

    @Override
    public void calcular(int anio, int mes) {
        try {
            this.restClient.post()
                .uri(rutaWebhook)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("anio", anio, "mes", mes))
                .retrieve()
                .toBodilessEntity();
        } catch (RestClientException e) {
            throw new BackendNoDisponibleException("No se pudo calcular el ranking: " + e.getMessage());
        }
    }
}
