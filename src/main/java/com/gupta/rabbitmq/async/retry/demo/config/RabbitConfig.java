package com.gupta.rabbitmq.async.retry.demo.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String MAIN_QUEUE = "order.queue";
    public static final String DLQ = "order.dlq";
    public static final String EXCHANGE = "order.exchange";
    public static final String DLX = "dlx.exchange";

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX);
    }

    @Bean
    public Queue mainQueue() {
        return QueueBuilder.durable(MAIN_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", DLQ)
                .build();
    }

    @Bean
    public Queue retryQueue() {
        return QueueBuilder.durable("order.retry")
                .withArgument("x-dead-letter-exchange", RabbitConfig.EXCHANGE)
                .withArgument("x-dead-letter-routing-key", "order.created")
                .withArgument("x-message-ttl", 10000) // 10 seconds delay
                .build();
    }

    @Bean
    public Queue deadLetterQueue() {

        return new Queue(DLQ);
    }

    @Bean
    public Binding bindingMain() {
        return BindingBuilder.bind(mainQueue()).to(exchange()).with("order.created");
    }

    @Bean
    public Binding bindingDlq() {

        return BindingBuilder.bind(deadLetterQueue()).to(dlxExchange()).with(DLQ);
    }
}
