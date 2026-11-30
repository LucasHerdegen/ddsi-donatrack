package com.donatrack.serviciologistica.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

  public static final String QUEUE_COORDENADAS = "coordenadas.queue";
  public static final String EXCHANGE_COORDENADAS = "coordenadas.exchange";
  public static final String ROUTING_KEY_COORDENADAS = "coordenadas.key";

  @Bean
  public Queue queueCoordenadas() {
    return new Queue(QUEUE_COORDENADAS, true);
  }

  @Bean
  public DirectExchange exchangeCoordenadas() {
    return new DirectExchange(EXCHANGE_COORDENADAS);
  }

  @Bean
  public Binding bindingCoordenadas() {
    return BindingBuilder.bind(queueCoordenadas())
        .to(exchangeCoordenadas())
        .with(ROUTING_KEY_COORDENADAS);
  }

  @Bean
  public Jackson2JsonMessageConverter messageConverter() {
    Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
    converter.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
    return converter;
  }
}
