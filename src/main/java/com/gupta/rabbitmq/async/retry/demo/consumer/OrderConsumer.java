package com.gupta.rabbitmq.async.retry.demo.consumer;


import com.gupta.rabbitmq.async.retry.demo.config.RabbitConfig;
import com.gupta.rabbitmq.async.retry.demo.exception.PermanentException;
import com.gupta.rabbitmq.async.retry.demo.exception.TransientException;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class OrderConsumer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitConfig.MAIN_QUEUE, ackMode = "MANUAL")
    public void consume(Message message, Channel channel) throws IOException {
        String payload = new String(message.getBody());
        long tag = message.getMessageProperties().getDeliveryTag();

        // Read retry count header (default 0)
        Integer retryCount = (Integer) message.getMessageProperties()
                .getHeaders()
                .getOrDefault("x-retry-count", 0);

        try {
            System.out.println("🟢 Processing message: " + payload);

            if (payload.contains("retry")) {
                throw new TransientException("Temporary issue");
            }

            if (payload.contains("error")) {
                throw new PermanentException("Bad data");
            }

            System.out.println("✅ Successfully processed: " + payload);
            channel.basicAck(tag, false);

        } catch (TransientException e) {
            if (retryCount < 3) {
                // Increment and requeue
                System.out.println("🔁 Retrying message (attempt " + (retryCount + 1) + "): " + payload);
                message.getMessageProperties().getHeaders().put("x-retry-count", retryCount + 1);
                rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "order.created", message);
                channel.basicAck(tag, false); // Ack original message to prevent requeue loop
            } else {
                System.out.println("💀 Max retries reached. Moving to DLQ: " + payload);
                channel.basicReject(tag, false);
            }

        } catch (PermanentException e) {
            System.out.println("💀 Sending to DLQ: " + payload);
            channel.basicReject(tag, false);

        } catch (Exception e) {
            System.out.println("❌ Unknown error: " + e.getMessage());
            channel.basicReject(tag, false);
        }
    }

}
