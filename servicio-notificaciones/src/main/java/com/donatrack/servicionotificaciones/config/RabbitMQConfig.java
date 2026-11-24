package com.donatrack.servicionotificaciones.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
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
  public DirectExchange eventosExchange()
  {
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

  //donacion.asignacion

 @Value("${donatrack.events.routing-keys.donacion.asignacion}")
 private String asignacionDeDonacionQueueRoutingKey;

 @Value("${donatrack.events.queues.donacion.asignacion}")
 private String asignacionDeDonacionQueueName;


 @Bean
  public Queue asignacionDeDonacionQueue() {
     return QueueBuilder.durable(asignacionDeDonacionQueueName).build();
 }

  @Bean
  public Binding donacionAsignadaBinding(@Qualifier("asignacionDeDonacionQueue")
          Queue asignacionDeDonacionQueue,
          DirectExchange eventosExchange
  ) {
    return BindingBuilder.bind(asignacionDeDonacionQueue)
            .to(eventosExchange)
            .with(asignacionDeDonacionQueueRoutingKey);
  }

  //donacion.traslado

  @Value("${donatrack.events.routing-keys.donacion.traslado}")
  private String donacionEnTrasladonacionQueueRoutingKey;

  @Value("${donatrack.events.queues.donacion.traslado}")
  private String donacionEnTrasladonacionQueueName;

  @Bean
  public Queue donacionEnTrasladonacionQueue() {return QueueBuilder.durable(donacionEnTrasladonacionQueueName).build();}

  @Bean
  public Binding donacionEntrasladoBinding(@Qualifier("donacionEnTrasladonacionQueue")
          Queue EnTrasladonacionQueue,
          DirectExchange eventosExchange
  ) {
    return BindingBuilder.bind(EnTrasladonacionQueue)
            .to(eventosExchange)
            .with(donacionEnTrasladonacionQueueRoutingKey);
  }

  //donacion.entregada

    @Value("${donatrack.events.routing-keys.donacion.entregada}")
    private String donacionEntregaQueueRoutingKey;

    @Value("${donatrack.events.queues.donacion.entregada}")
    private String donacionEntregaQueueName;

    @Bean
    public Queue donacionEntregaQueue() {return QueueBuilder.durable(donacionEntregaQueueName).build();}

  @Bean
  public Binding donacionEntregadaBinding(@Qualifier("donacionEntregaQueue")
          Queue donacionEntregaQueue,
          DirectExchange eventosExchange
  ) {
    return BindingBuilder.bind(donacionEntregaQueue)
            .to(eventosExchange)
            .with(donacionEntregaQueueRoutingKey);
  }

  //donacion.fallida

    @Value("${donatrack.events.routing-keys.donacion.fallida}")
    private String donacionNoEntregaQueueRoutingKey;

    @Value("${donatrack.events.queues.donacion.fallida}")
    private String donacionNoEntregaQueueName;

    @Bean
    public Queue donacionNoEntregaQueue() {return QueueBuilder.durable(donacionNoEntregaQueueName).build();}

  @Bean
  public Binding donacionNoEntregadaBinding(@Qualifier("donacionNoEntregaQueue")
          Queue donacionNoEntregaQueue,
          DirectExchange eventosExchange
  ) {
    return BindingBuilder.bind(donacionNoEntregaQueue)
            .to(eventosExchange)
            .with(donacionNoEntregaQueueRoutingKey);
  }

 //misión.cumplida

    @Value("${donatrack.events.routing-keys.incentivos.mision.cumplida}")
    private String misionCumplidaQueueRoutingKey;

    @Value("${donatrack.events.queues.incentivos.mision.cumplida}")
    private String misionCumplidaQueueName;

    @Bean
    public Queue misionCumplidaQueue() {return QueueBuilder.durable(misionCumplidaQueueName).build();}


  @Bean
  public Binding incentivosMisionCumplidaBinding(@Qualifier("misionCumplidaQueue")
          Queue misionQueue,
          DirectExchange eventosExchange
  ) {
    return BindingBuilder.bind(misionQueue)
            .to(eventosExchange)
            .with(misionCumplidaQueueRoutingKey);
  }

  //insignia.cumplida

    @Value("${donatrack.events.routing-keys.incentivos.insignia}")
    private String insigniaCumplidaQueueRoutingKey;

    @Value("${donatrack.events.queues.incentivos.insignia}")
    private String insigniaCumplidaQueueName;

    @Bean
    public Queue insigniaCumplidaQueue() {return QueueBuilder.durable(insigniaCumplidaQueueName).build();}

  @Bean
  public Binding insigniaCumplidaBinding(@Qualifier("insigniaCumplidaQueue")
          Queue insigniaQueue,
          DirectExchange eventosExchange
  ) {
    return BindingBuilder.bind(insigniaQueue)
            .to(eventosExchange)
            .with(insigniaCumplidaQueueRoutingKey);
  }

  //cambio.categoria

    @Value("${donatrack.events.routing-keys.incentivos.categoria}")
    private String categoriaQueueRoutingKey;

    @Value("${donatrack.events.queues.incentivos.categoria}")
    private String categoriaQueueName;

    @Bean
    public Queue categoriaQueue() {return QueueBuilder.durable(categoriaQueueName).build();}

  @Bean
  public Binding incentivosCambioCategoriaBinding(@Qualifier("categoriaQueue")
          Queue categoriaCambioQueue,
          DirectExchange eventosExchange
  ) {
    return BindingBuilder.bind(categoriaCambioQueue)
            .to(eventosExchange)
            .with(categoriaQueueRoutingKey);
  }

  // donante.contacto.actualizado
  @Value("${donatrack.events.routing-keys.donante-contacto-actualizado}")
  private String donanteContactoActualizadoRoutingKey;

  @Value("${donatrack.events.queues.donante-contacto-actualizado}")
  private String donanteContactoActualizadoQueueName;

  @Bean
  public Queue donanteContactoActualizadoQueue() {
    return QueueBuilder.durable(donanteContactoActualizadoQueueName).build();
  }

  @Bean
  public Binding donanteContactoActualizadoBinding(
      @Qualifier("donanteContactoActualizadoQueue") Queue donanteContactoActualizadoQueue,
      DirectExchange eventosExchange) {
    return BindingBuilder.bind(donanteContactoActualizadoQueue)
        .to(eventosExchange)
        .with(donanteContactoActualizadoRoutingKey);
  }

  // usuario.registrado (auth.topic)
  @Value("${donatrack.events.auth-exchange:auth.topic}")
  private String authExchangeName;

  @Value("${donatrack.events.routing-keys.usuario-registrado:usuario.registrado}")
  private String usuarioRegistradoRoutingKey;

  @Value("${donatrack.events.queues.usuario-registrado:notificaciones.usuario.registrado.queue}")
  private String usuarioRegistradoQueueName;

  @Bean
  public TopicExchange authExchange() {
    return new TopicExchange(authExchangeName, true, false);
  }

  @Bean
  public Queue usuarioRegistradoQueue() {
    return QueueBuilder.durable(usuarioRegistradoQueueName).build();
  }

  @Bean
  public Binding usuarioRegistradoBinding(
      @Qualifier("usuarioRegistradoQueue") Queue usuarioRegistradoQueue,
      TopicExchange authExchange) {
    return BindingBuilder.bind(usuarioRegistradoQueue)
        .to(authExchange)
        .with(usuarioRegistradoRoutingKey);
  }

  @Bean
  public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
    RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
    rabbitAdmin.setAutoStartup(true);
    return rabbitAdmin;
  }

  @Bean
  public MessageConverter messageConverter() {
    Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
    converter.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
    return converter;
  }
}
