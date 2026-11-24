package com.donatrack.servicioincentivos.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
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
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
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

  @Value("${donatrack.events.auth-exchange}")
  private String authExchangeName;

  @Value("${donatrack.events.routing-keys.nueva-notificacion}")
  private String nuevaNotificacionRoutingKey;

  @Value("${donatrack.events.queues.nueva-notificacion}")
  private String nuevaNotificacionQueueName;

  @Value("${donatrack.events.queues.nueva-donacion}")
  private String donacionCreadaQueueName;

  @Value("${donatrack.events.routing-keys.nueva-donacion}")
  private String donacionCreadaRoutingKey;

  @Value("${donatrack.events.queues.nueva-entrega}")
  private String donacionEntregadaQueueName;

  @Value("${donatrack.events.routing-keys.nueva-entrega}")
  private String donacionEntregadaRoutingKey;

  @Value("${donatrack.events.queues.donacion-asignada}")
  private String donacionAsignadaQueueName;

  @Value("${donatrack.events.routing-keys.donacion-asignada}")
  private String donacionAsignadaRoutingKey;

  @Value("${donatrack.events.queues.donacion-fallida:incentivos.donacion.fallida.queue}")
  private String donacionFallidaQueueName;

  @Value("${donatrack.events.routing-keys.donacion-fallida:donacion.fallida}")
  private String donacionFallidaRoutingKey;

  @Value("${donatrack.events.queues.usuario-registrado}")
  private String usuarioRegistradoQueueName;

  @Value("${donatrack.events.routing-keys.usuario-registrado}")
  private String usuarioRegistradoRoutingKey;

  @Value("${donatrack.events.queues.donante-actualizado}")
  private String donanteActualizadoQueueName;

  @Value("${donatrack.events.routing-keys.donante-actualizado}")
  private String donanteActualizadoRoutingKey;

  @Bean
  public DirectExchange eventosExchange() {
    return new DirectExchange(eventosExchangeName, true, false);
  }

  @Bean
  public TopicExchange donacionesTopicExchange() {
    return new TopicExchange("donaciones.topic");
  }

  @Bean
  public TopicExchange authTopicExchange() {
    return new TopicExchange(authExchangeName);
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

  @Bean
  public Queue donacionAsignadaQueue() {
    return QueueBuilder.durable(donacionAsignadaQueueName).build();
  }

  @Bean
  public Binding donacionAsignadaBinding(Queue donacionAsignadaQueue,
      TopicExchange donacionesTopicExchange) {
    return BindingBuilder.bind(donacionAsignadaQueue)
        .to(donacionesTopicExchange)
        .with(donacionAsignadaRoutingKey);
  }

  @Bean
  public Queue donacionFallidaQueue() {
    return QueueBuilder.durable(donacionFallidaQueueName).build();
  }

  @Bean
  public Binding donacionFallidaBinding(Queue donacionFallidaQueue,
      TopicExchange donacionesTopicExchange) {
    return BindingBuilder.bind(donacionFallidaQueue)
        .to(donacionesTopicExchange)
        .with(donacionFallidaRoutingKey);
  }

  @Bean
  public Queue usuarioRegistradoQueue() {
    return QueueBuilder.durable(usuarioRegistradoQueueName).build();
  }

  @Bean
  public Binding usuarioRegistradoBinding(Queue usuarioRegistradoQueue,
      TopicExchange authTopicExchange) {
    return BindingBuilder.bind(usuarioRegistradoQueue).to(authTopicExchange).with(usuarioRegistradoRoutingKey);
  }

  @Bean
  public Queue donanteActualizadoQueue() {
    return QueueBuilder.durable(donanteActualizadoQueueName).build();
  }

  @Bean
  public Binding donanteActualizadoBinding(
      Queue donanteActualizadoQueue, TopicExchange donacionesTopicExchange) {
    return BindingBuilder.bind(donanteActualizadoQueue)
        .to(donacionesTopicExchange)
        .with(donanteActualizadoRoutingKey);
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
    ObjectMapper objectMapper = JsonMapper.builder().findAndAddModules().build();
    Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
    converter.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
    return converter;
  }

}
