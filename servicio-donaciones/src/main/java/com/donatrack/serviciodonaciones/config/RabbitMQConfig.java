package com.donatrack.serviciodonaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig
{

  public static final String EXCHANGE_NAME = "donaciones.topic";

  public static final String QUEUE_PLANIFICADA = "sd.donacion.planificada.queue";
  public static final String QUEUE_EN_TRASLADO = "sd.donacion.en_traslado.queue";
  public static final String QUEUE_ENTREGADA = "sd.donacion.entregada.queue";
  public static final String QUEUE_FALLIDA = "sd.donacion.fallida.queue";
  public static final String QUEUE_DEVUELTA = "sd.donacion.devuelta.queue";
  public static final String QUEUE_USUARIO_REGISTRADO = "sd.usuario.registrado.queue";

  public static final String ROUTING_KEY_PLANIFICADA = "donacion.planificada";
  public static final String ROUTING_KEY_EN_TRASLADO = "donacion.en_traslado";
  public static final String ROUTING_KEY_ENTREGADA = "donacion.entregada";
  public static final String ROUTING_KEY_FALLIDA = "donacion.fallida";
  public static final String ROUTING_KEY_DEVUELTA = "donacion.devuelta";

  public static final String ROUTING_KEY_CREADA = "donacion.creada";
  public static final String ROUTING_KEY_ASIGNADA = "donacion.asignada";
  public static final String ROUTING_KEY_INACTIVO = "donante.inactivo";
  public static final String ROUTING_KEY_DONANTE_ACTUALIZADO = "donante.actualizado";
  
  public static final String EXCHANGE_AUTH_NAME = "auth.topic";
  public static final String ROUTING_KEY_USUARIO_REGISTRADO = "usuario.registrado";
  public static final String ROUTING_KEY_CREAR_USUARIO = "usuario.crear";

  public static final String EXCHANGE_EVENTS_NAME = "eventos";
  public static final String ROUTING_KEY_NUEVA_NOTIFICACION = "nueva.notificacion";
  public static final String ROUTING_KEY_DONACION_ASIGNACION = "donacion.asignacion";
  public static final String ROUTING_KEY_DONANTE_CONTACTO_ACTUALIZADO =
      "donante.contacto.actualizado";

  @Bean
  public DirectExchange eventosExchange()
  {
    return new DirectExchange(EXCHANGE_EVENTS_NAME);
  }

  @Bean
  public TopicExchange donacionesExchange()
  {
    return new TopicExchange(EXCHANGE_NAME);
  }

  @Bean
  public TopicExchange authExchange()
  {
    return new TopicExchange(EXCHANGE_AUTH_NAME);
  }

  @Bean
  public Queue usuarioRegistradoQueue()
  {
    return new Queue(QUEUE_USUARIO_REGISTRADO, true);
  }

  @Bean
  public Binding bindingUsuarioRegistrado(Queue usuarioRegistradoQueue, TopicExchange authExchange)
  {
    return BindingBuilder.bind(usuarioRegistradoQueue).to(authExchange).with(ROUTING_KEY_USUARIO_REGISTRADO);
  }

  @Bean
  public Queue planificadaQueue()
  {
    return new Queue(QUEUE_PLANIFICADA, true);
  }

  @Bean
  public Queue enTrasladoQueue()
  {
    return new Queue(QUEUE_EN_TRASLADO, true);
  }

  @Bean
  public Queue entregadaQueue()
  {
    return new Queue(QUEUE_ENTREGADA, true);
  }

  @Bean
  public Queue fallidaQueue()
  {
    return new Queue(QUEUE_FALLIDA, true);
  }

  @Bean
  public Queue devueltaQueue()
  {
    return new Queue(QUEUE_DEVUELTA, true);
  }

  @Bean
  public Binding bindingPlanificada(Queue planificadaQueue, TopicExchange donacionesExchange)
  {
    return BindingBuilder.bind(planificadaQueue).to(donacionesExchange).with(ROUTING_KEY_PLANIFICADA);
  }

  @Bean
  public Binding bindingEnTraslado(Queue enTrasladoQueue, TopicExchange donacionesExchange)
  {
    return BindingBuilder.bind(enTrasladoQueue).to(donacionesExchange).with(ROUTING_KEY_EN_TRASLADO);
  }

  @Bean
  public Binding bindingEntregada(Queue entregadaQueue, TopicExchange donacionesExchange)
  {
    return BindingBuilder.bind(entregadaQueue).to(donacionesExchange).with(ROUTING_KEY_ENTREGADA);
  }

  @Bean
  public Binding bindingFallida(Queue fallidaQueue, TopicExchange donacionesExchange)
  {
    return BindingBuilder.bind(fallidaQueue).to(donacionesExchange).with(ROUTING_KEY_FALLIDA);
  }

  @Bean
  public Binding bindingDevuelta(Queue devueltaQueue, TopicExchange donacionesExchange)
  {
    return BindingBuilder.bind(devueltaQueue).to(donacionesExchange).with(ROUTING_KEY_DEVUELTA);
  }

  @Bean
  public MessageConverter jsonMessageConverter()
  {
    return new Jackson2JsonMessageConverter();
  }

  @Bean
  public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory)
  {
    RabbitAdmin admin = new RabbitAdmin(connectionFactory);
    admin.setAutoStartup(true);
    return admin;
  }

  @Bean
  public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory)
  {
    final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
    rabbitTemplate.setMessageConverter(jsonMessageConverter());
    return rabbitTemplate;
  }
}
