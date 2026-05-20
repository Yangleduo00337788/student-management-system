package com.student.common.mq.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_DIRECT = "student.direct";
    public static final String EXCHANGE_FANOUT = "student.fanout";
    public static final String EXCHANGE_TOPIC = "student.topic";

    public static final String QUEUE_NOTICE = "student.queue.notice";
    public static final String QUEUE_EMAIL = "student.queue.email";
    public static final String QUEUE_AI = "student.queue.ai";
    public static final String QUEUE_SCORE = "student.queue.score";

    public static final String ROUTING_NOTICE = "student.routing.notice";
    public static final String ROUTING_EMAIL = "student.routing.email";
    public static final String ROUTING_AI = "student.routing.ai";
    public static final String ROUTING_SCORE = "student.routing.score";

    @Bean
    public DirectExchange directExchange() {
        return ExchangeBuilder.directExchange(EXCHANGE_DIRECT).durable(true).build();
    }

    @Bean
    public FanoutExchange fanoutExchange() {
        return ExchangeBuilder.fanoutExchange(EXCHANGE_FANOUT).durable(true).build();
    }

    @Bean
    public TopicExchange topicExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_TOPIC).durable(true).build();
    }

    @Bean
    public Queue noticeQueue() {
        return QueueBuilder.durable(QUEUE_NOTICE).build();
    }

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(QUEUE_EMAIL).build();
    }

    @Bean
    public Queue aiQueue() {
        return QueueBuilder.durable(QUEUE_AI).build();
    }

    @Bean
    public Queue scoreQueue() {
        return QueueBuilder.durable(QUEUE_SCORE).build();
    }

    @Bean
    public Binding noticeBinding() {
        return BindingBuilder.bind(noticeQueue()).to(directExchange()).with(ROUTING_NOTICE);
    }

    @Bean
    public Binding emailBinding() {
        return BindingBuilder.bind(emailQueue()).to(directExchange()).with(ROUTING_EMAIL);
    }

    @Bean
    public Binding aiBinding() {
        return BindingBuilder.bind(aiQueue()).to(directExchange()).with(ROUTING_AI);
    }

    @Bean
    public Binding scoreBinding() {
        return BindingBuilder.bind(scoreQueue()).to(directExchange()).with(ROUTING_SCORE);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                System.err.println("消息发送失败: " + cause);
            }
        });
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        factory.setPrefetchCount(10);
        return factory;
    }
}
