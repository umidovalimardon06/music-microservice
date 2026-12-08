package uz.resourceservice.infrasructure.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfiguration {
    public static final String RESOURCE_UPLOADED_QUEUE = "resource.uploaded";

    @Bean
    public Queue resourceUploadedQueue() {
        return new Queue(RESOURCE_UPLOADED_QUEUE, true);
    }

    @Bean
    public ApplicationRunner declareQueue(AmqpAdmin amqpAdmin) {
        return args -> amqpAdmin.initialize();
    }
}