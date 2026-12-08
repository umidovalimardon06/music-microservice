package uz.resourceservice.infrasructure.messaging;

import java.nio.charset.StandardCharsets;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.stereotype.Component;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import uz.resourceservice.application.port.out.ResourceMsgPublisher;

@Component
public class RabbitResourceMsgPublisher implements ResourceMsgPublisher {
    private final RabbitTemplate rabbitClient;
    private final Logger log = LoggerFactory.getLogger(RabbitResourceMsgPublisher.class);

    public RabbitResourceMsgPublisher(RabbitTemplate rabbitClient) {
        this.rabbitClient = rabbitClient;
    }

    @Override
    public void publishUploadedResourceId(Long resourceId) {
        String messageBody = constructMessageBody(resourceId);
        Message message = MessageBuilder
                .withBody(messageBody.getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding(StandardCharsets.UTF_8.name())
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .build();
        rabbitClient.send("","resource.uploaded", message);
        log.info("## Uploaded resource ID published: {}", resourceId);
    }

    private static @NonNull String constructMessageBody(Long resourceId) {
        return "{\"resourceId\":" + resourceId + "}";
    }
}