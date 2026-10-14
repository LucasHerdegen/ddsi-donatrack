package com.donatrack.servicioincentivos.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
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

  //subcripcion a Donaciones
  @Value("${donatrack.events.queues.nueva-donacion}")
  private String donacionCreadaQueueName;

  @Value("${donatrack.events.routing-keys.nueva-donacion}")
  private String donacionCreadaRoutingKey;

  @Value("${donatrack.events.queues.nueva-entrega}")
  private String donacionEntregadaQueueName;

  @Value("${donatrack.events.routing-keys.nueva-entrega}")
  private String donacionEntregadaRoutingKey;

  @Value("${donatrack.events.queues.incentivos-mision-cumplida}")
  private String incentivosMisionCumplidaQueueName;

  @Value("${donatrack.events.routing-keys.incentivos-mision-cumplida}")
  private String incentivosMisionCumplidaRoutingKey;

  @Value("${donatrack.events.queues.incentivos-insignia}")
  private String incentivosInsigniaQueueName;

  @Value("${donatrack.events.routing-keys.incentivos-insignia}")
  private String incentivosInsigniaRoutingKey;

  @Value("${donatrack.events.queues.incentivos-categoria}")
  private String incentivosCategoriaQueueName;

  @Value("${donatrack.events.routing-keys.incentivos-categoria}")
  private String incentivosCategoriaRoutingKey;

  @Bean
  public DirectExchange eventosExchange() {
    return new DirectExchange(eventosExchangeName, true, false);
  }

  @Bean
  public TopicExchange donacionesTopicExchange() {
    return new TopicExchange("donaciones.topic");
  }

  @Bean
  public Queue donacionCreadaQueue() {
    return QueueBuilder.durable(donacionCreadaQueueName).build();
  }

  @Bean
  public Binding donacionCreadaBinding(Queue donacionCreadaQueue,
      TopicExchange donacionesTopicExchange) {
    return BindingBuilder.bind(donacionCreadaQueue).to(donacionesTopicExchange).with(donacionCreadaRoutingKey);
  }

  @Bean
  public Queue entregaEntregadaQueue() {
    return QueueBuilder.durable(donacionEntregadaQueueName).build();
  }

  @Bean
  public Binding entregaEntregadaBinding(Queue entregaEntregadaQueue,
      TopicExchange donacionesTopicExchange) {
    return BindingBuilder.bind(entregaEntregadaQueue).to(donacionesTopicExchange).with(donacionEntregadaRoutingKey);
  }
  // subcripcion a incentivos

  @Bean
  public Queue incentivosMisionCumplidaQueue() {
    return QueueBuilder.durable(incentivosMisionCumplidaQueueName).build();
  }

  @Bean
  public Binding incentivosMisionCumplidaBinding(Queue incentivosMisionCumplidaQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(incentivosMisionCumplidaQueue).to(eventosExchange)
        .with(incentivosMisionCumplidaRoutingKey);
  }

  @Bean
  public Queue incentivosInsigniaQueue() {
    return QueueBuilder.durable(incentivosInsigniaQueueName).build();
  }

  @Bean
  public Binding incentivosInsigniaBinding(Queue incentivosInsigniaQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(incentivosInsigniaQueue).to(eventosExchange).with(incentivosInsigniaRoutingKey);
  }

  @Bean
  public Queue incentivosCategoriaQueue() {
    return QueueBuilder.durable(incentivosCategoriaQueueName).build();
  }

  @Bean
  public Binding incentivosCategoriaBinding(Queue incentivosCategoriaQueue, DirectExchange eventosExchange) {
    return BindingBuilder.bind(incentivosCategoriaQueue).to(eventosExchange).with(incentivosCategoriaRoutingKey);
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
