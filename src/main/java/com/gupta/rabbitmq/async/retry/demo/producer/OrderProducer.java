package com.gupta.rabbitmq.async.retry.demo.producer;

import com.gupta.rabbitmq.async.retry.demo.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class OrderProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendOrder(String orderJson) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE, "order.created", orderJson);
        System.out.println("📤 Sent message: " + orderJson);
    }
}
