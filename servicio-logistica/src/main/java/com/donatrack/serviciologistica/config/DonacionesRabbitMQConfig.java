package com.donatrack.serviciologistica.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DonacionesRabbitMQConfig {

  @Value("${donatrack.donaciones.events.exchange:donaciones.topic}")
  private String exchange;

  public static final String ASIGNACION_QUEUE = "donaciones_asignada_queue";

  @Bean
  public TopicExchange createExchange() {
    return new TopicExchange(exchange);
  }

  @Bean
  public Queue createDonacionAsignadaQueue() {
    return new Queue(ASIGNACION_QUEUE, true);
  }

  @Bean
  public Binding createBindingDonaciones() {
    return BindingBuilder.bind(this.createDonacionAsignadaQueue())
        .to(this.createExchange())
        .with("donacion.asignada");
  }
}
