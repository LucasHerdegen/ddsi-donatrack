package com.donatrack.servicioautenticacion.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig
{

  public static final String EXCHANGE_AUTH_NAME = "auth.topic";
  public static final String ROUTING_KEY_USUARIO_REGISTRADO = "usuario.registrado";
  
  public static final String QUEUE_CREAR_USUARIO = "auth.crear.usuario.queue";
  public static final String ROUTING_KEY_CREAR_USUARIO = "usuario.crear";

  @Bean
  public TopicExchange authExchange()
  {
    return new TopicExchange(EXCHANGE_AUTH_NAME);
  }

  @Bean
  public Queue crearUsuarioQueue()
  {
    return new Queue(QUEUE_CREAR_USUARIO, true);
  }

  @Bean
  public Binding bindingCrearUsuario(org.springframework.amqp.core.Queue crearUsuarioQueue, TopicExchange authExchange)
  {
    return BindingBuilder.bind(crearUsuarioQueue).to(authExchange).with(ROUTING_KEY_CREAR_USUARIO);
  }

  @Bean
  public MessageConverter jsonMessageConverter()
  {
    return new Jackson2JsonMessageConverter();
  }

  @Bean
  public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory)
  {
    RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
    rabbitTemplate.setMessageConverter(jsonMessageConverter());
    return rabbitTemplate;
  }
}
