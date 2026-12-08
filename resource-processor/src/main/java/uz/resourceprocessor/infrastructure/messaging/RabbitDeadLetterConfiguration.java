package uz.resourceprocessor.infrastructure.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.Binding;
import org.springframework.context.annotation.Bean;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;

@Configuration
public class RabbitDeadLetterConfiguration {
    @Bean
    public DirectExchange resourceDeadLetterExchange() {
        return new DirectExchange("resource.dlx", true, false);
    }

    @Bean
    public Queue resourceDeadLetterQueue() {
        return new Queue("resource.uploaded.dlq", true);
    }

    @Bean
    public Binding resourceDeadLetterBinding() {
        return BindingBuilder
                .bind(resourceDeadLetterQueue())
                .to(resourceDeadLetterExchange())
                .with("resource.failed");
    }

    @Bean
    public MessageRecoverer messageRecoverer() {
        return new RejectAndDontRequeueRecoverer();
    }
}