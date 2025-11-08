package com.gupta.rabbitmq.async.retry.demo.reprocessor;

import com.gupta.rabbitmq.async.retry.demo.config.RabbitConfig;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class DlqReprocessor {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 30000)
    public void reprocess() {
        Message msg;
        while ((msg = rabbitTemplate.receive(RabbitConfig.DLQ)) != null) {
            String body = new String(msg.getBody());
            System.out.println("♻️ Reprocessing from DLQ: " + body);
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "order.created", body);
        }
    }
}
