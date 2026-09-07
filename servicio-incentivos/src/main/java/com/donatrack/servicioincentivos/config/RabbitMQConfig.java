package com.donatrack.servicioincentivos.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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

  //subcripcion a
  @Value("${donatrack.events.queues.nueva-donacion}")
  private String donacionCreadaQueueName;

  @Value("${donatrack.events.routing-keys.nueva-donacion}")
  private String donacionCreadaRoutingKey;


  @Value("${donatrack.events.queues.nueva-entrega}")
  private String entregaEntregadaQueueName;

  @Value("${donatrack.events.routing-keys.nueva-entrega}")
  private String entregaEntregadaRoutingKey;

  @Bean
  public DirectExchange eventosExchange() {
    return new DirectExchange(eventosExchangeName, true, false);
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
  public Queue donacionCreadaQueue() {
    return QueueBuilder.durable(donacionCreadaQueueName).build();
  }

  @Bean
  public Binding donacionCreadaBinding(Queue donacionCreadaQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(donacionCreadaQueue).to(eventosExchange).with(donacionCreadaRoutingKey);
  }

  @Bean
  public Queue entregaEntregadaQueue() {
    return QueueBuilder.durable(entregaEntregadaQueueName).build();
  }

  @Bean
  public Binding entregaEntregadaBinding(Queue entregaEntregadaQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(entregaEntregadaQueue).to(eventosExchange).with(entregaEntregadaRoutingKey);
  }

  @Bean
  public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
    return new RabbitAdmin(connectionFactory);
  }

  @Bean
  public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
    RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
    rabbitTemplate.setMessageConverter(jsonMessageConverter());
    return rabbitTemplate;
  }

  @Bean
  public MessageConverter jsonMessageConverter() {
    return new Jackson2JsonMessageConverter();
  }

}
