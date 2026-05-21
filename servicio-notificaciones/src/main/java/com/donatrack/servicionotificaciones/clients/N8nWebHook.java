package com.donatrack.servicionotificaciones.clients;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.donatrack.servicionotificaciones.dto.NotificacionInsignia;

@Service
public class N8nWebHook {
    private final RestClient restClient;

    public N8nWebHook(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://localhost:5678").build();
    }

    public void enviarInsignia(NotificacionInsignia dto) {
        restClient.post()
                .uri("/webhook-test/ee97e231-5504-4dad-bcda-c1d005921b8f")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }
}


