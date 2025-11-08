package com.gupta.rabbitmq.async.retry.demo;

import com.gupta.rabbitmq.async.retry.demo.producer.OrderProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RabbitmqAsyncRetryDemoApplication  implements CommandLineRunner {

    @Autowired
    private OrderProducer producer;

    public static void main(String[] args) {
        SpringApplication.run(RabbitmqAsyncRetryDemoApplication.class, args);
    }

    public void run(String... args) {
        producer.sendOrder("Order 1 - success");
        producer.sendOrder("Order 2 - retry");
        producer.sendOrder("Order 3 - error");
    }
}
