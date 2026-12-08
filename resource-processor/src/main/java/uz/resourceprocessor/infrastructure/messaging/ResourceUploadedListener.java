package uz.resourceprocessor.infrastructure.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.stereotype.Component;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import uz.resourceprocessor.application.ResourceProcessingService;
import uz.resourceprocessor.infrastructure.messaging.dto.ResourceUploaded;

@Component
public class ResourceUploadedListener {
    private final JsonMapper mapper;
    private final ResourceProcessingService prcService;
    private final Logger log = LoggerFactory.getLogger(ResourceUploadedListener.class);

    public ResourceUploadedListener(ResourceProcessingService prcService, JsonMapper mapper) {
        this.prcService = prcService;
        this.mapper = mapper;
    }

    @RabbitListener(queues = "resource.uploaded")
    public void onResourceUploaded(Message message) {
        ResourceUploaded msg = mapper.readValue(message.getBody(), ResourceUploaded.class);
        Long createdSongMetadataId = prcService.process(msg.resourceId());
        log.info("## Resource processed successfully. Created song metadata ID: {}", createdSongMetadataId);
    }
}