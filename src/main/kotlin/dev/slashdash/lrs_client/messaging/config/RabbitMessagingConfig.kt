package dev.slashdash.lrs_client.messaging.config

import dev.slashdash.lrs_client.messaging.data.EnrollmentCreatedMessaging
import org.springframework.amqp.core.Binding
import org.springframework.amqp.core.BindingBuilder
import org.springframework.amqp.core.DirectExchange
import org.springframework.amqp.core.Queue
import org.springframework.amqp.core.QueueBuilder
import org.springframework.amqp.core.TopicExchange
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.support.converter.JacksonJavaTypeMapper
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitMessagingConfig {
  @Bean
  fun enrollmentCreatedExchange(): TopicExchange =
    TopicExchange(EnrollmentCreatedMessaging.EXCHANGE, true, false)

  @Bean
  fun enrollmentCreatedDeadLetterExchange(): DirectExchange =
    DirectExchange(EnrollmentCreatedMessaging.DEAD_LETTER_EXCHANGE, true, false)

  @Bean
  fun enrollmentCreatedQueue(): Queue =
    QueueBuilder
      .durable(EnrollmentCreatedMessaging.QUEUE)
      .deadLetterExchange(EnrollmentCreatedMessaging.DEAD_LETTER_EXCHANGE)
      .deadLetterRoutingKey(EnrollmentCreatedMessaging.DEAD_LETTER_ROUTING_KEY)
      .build()

  @Bean
  fun enrollmentCreatedDeadLetterQueue(): Queue =
    QueueBuilder.durable(EnrollmentCreatedMessaging.DEAD_LETTER_QUEUE).build()

  @Bean
  fun enrollmentCreatedBinding(
    enrollmentCreatedQueue: Queue,
    enrollmentCreatedExchange: TopicExchange,
  ): Binding =
    BindingBuilder
      .bind(enrollmentCreatedQueue)
      .to(enrollmentCreatedExchange)
      .with(EnrollmentCreatedMessaging.ROUTING_KEY)

  @Bean
  fun enrollmentCreatedDeadLetterBinding(
    enrollmentCreatedDeadLetterQueue: Queue,
    enrollmentCreatedDeadLetterExchange: DirectExchange,
  ): Binding =
    BindingBuilder
      .bind(enrollmentCreatedDeadLetterQueue)
      .to(enrollmentCreatedDeadLetterExchange)
      .with(EnrollmentCreatedMessaging.DEAD_LETTER_ROUTING_KEY)

  @Bean
  fun rabbitMessageConverter(): MessageConverter =
    JacksonJsonMessageConverter().apply {
      setTypePrecedence(JacksonJavaTypeMapper.TypePrecedence.INFERRED)
    }

  @Bean
  fun rabbitTemplate(
    connectionFactory: ConnectionFactory,
    rabbitMessageConverter: MessageConverter,
  ): RabbitTemplate =
    RabbitTemplate(connectionFactory).apply {
      messageConverter = rabbitMessageConverter
      setMandatory(true)
    }
}
