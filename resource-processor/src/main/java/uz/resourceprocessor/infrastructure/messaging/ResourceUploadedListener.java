package uz.resourceprocessor.infrastructure.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.stereotype.Component;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import uz.resourceprocessor.application.ResourceProcessingService;

@Component
public class ResourceUploadedListener {
    private final JsonMapper jsonMapper;
    private final ResourceProcessingService processingService;
    private final Logger log = LoggerFactory.getLogger(ResourceUploadedListener.class);

    public ResourceUploadedListener(ResourceProcessingService processingService,
                                    JsonMapper jsonMapper) {
        this.processingService = processingService;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "resource.uploaded")
    public void onResourceUploaded(Message message) {
        ResourceUploadedMessage event = jsonMapper.readValue(
                message.getBody(),
                ResourceUploadedMessage.class
        );
        Long songId = processingService.process(event.resourceId());
        System.out.println("Resource processed: " + songId);
    }
}