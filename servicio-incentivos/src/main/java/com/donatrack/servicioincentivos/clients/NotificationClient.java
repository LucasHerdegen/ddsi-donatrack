package com.donatrack.servicioincentivos.clients;

import com.donatrack.servicioincentivos.dto.NotificaionCategoriaResponse;
import com.donatrack.servicioincentivos.dto.NotificaionMisionResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
//api/notificaiones/ donates/misioes
//                    donates/categorias
@Component

public class NotificationClient {

  private final RestClient ClienteNotification;

  public NotificationClient(@Value("${notificaciones.url}") String BaseUrl) {
      this.ClienteNotification = RestClient.builder().baseUrl(BaseUrl).build();
  }
  public void enviarMisionCompletada(NotificaionMisionResponse notificacion){
    this.ClienteNotification.post().uri("/donante/misiones").body(notificacion).retrieve().toBodilessEntity();
    }

  public void enviarCategoriaCompletada(NotificaionCategoriaResponse notificacion){
    this.ClienteNotification.post().uri("/donante/categorias").body(notificacion).retrieve().toBodilessEntity();
  }
}

