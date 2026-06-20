package com.donatrack.servicionotificaciones.config;


import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {

  @Value("${donatrack.events.exchange}")
  private String eventosExchangeName;

  @Value("${donatrack.events.routing-keys.nueva-notificacion}")
  private String nuevaNotificacionRoutingKey;

  @Value("${donatrack.events.queues.nueva-notificacion}")
  private String nuevaNotificacionQueueName;

  @Bean
  public DirectExchange eventosExchange() {
    return new DirectExchange(eventosExchangeName,true, false);

  }

  @Bean
  public Queue nuevaNotificacionQueue() {
    return QueueBuilder.durable(nuevaNotificacionQueueName).build();
  }

  @Bean
  public Binding nuevaNotificacionBinding(Queue nuevaNotificacionQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(nuevaNotificacionQueue).to(eventosExchange).with(nuevaNotificacionRoutingKey);
  }



    @Bean
    public MessageConverter jsonMessageConverter() {
      return new Jackson2JsonMessageConverter();
    }
}
