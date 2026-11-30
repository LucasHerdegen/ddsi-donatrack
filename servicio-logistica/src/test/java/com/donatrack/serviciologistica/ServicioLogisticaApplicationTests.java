package com.donatrack.serviciologistica;

import com.mongodb.client.MongoClient;
import dev.morphia.Datastore;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
    "spring.rabbitmq.listener.simple.auto-startup=false",
    "spring.rabbitmq.dynamic=false",
    "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration"
})
class ServicioLogisticaApplicationTests
{

  @MockitoBean
  private MongoClient mongoClient;

  @MockitoBean
  private Datastore datastore;

  @MockitoBean
  private ConnectionFactory connectionFactory;

  @Test
  void contextLoads()
  {
  }

}
