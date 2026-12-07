package uz.resourceservice.application;

import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import uz.resourceservice.domain.AudioResource;
import uz.resourceservice.application.port.AudioStorage;
import uz.resourceservice.domain.AudioResourceRepository;
import org.springframework.beans.factory.annotation.Value;
import uz.resourceservice.application.port.ResourceMsgPublisher;
import uz.resourceservice.application.exception.EmptyAudioException;
import uz.resourceservice.application.exception.AudioNotFoundException;

@Service
public class AudioService {
    private final String bucket;
    private final AudioStorage storage;
    private final ResourceMsgPublisher msgPublisher;
    private final AudioResourceRepository repository;

    public AudioService(
            AudioResourceRepository repository,
            AudioStorage storage,
            ResourceMsgPublisher msgPublisher,
            @Value("${storage.s3.bucket}") String bucket) {
        this.repository = repository;
        this.storage = storage;
        this.msgPublisher = msgPublisher;
        this.bucket = bucket;
    }

    public AudioResource upload(byte[] audio) {
        if (audio == null || audio.length == 0) throw new EmptyAudioException("Audio must not be empty");
        String objectKey = constructObjectKey();
        storage.upload(bucket,objectKey,audio);

        AudioResource resourceObject = AudioResource.createAudioResource(bucket, objectKey, audio.length);
        AudioResource savedResource = repository.save(resourceObject);
        msgPublisher.publishUploadedResourceId(savedResource.getId());
        return savedResource;
    }

    public byte[] download(Long id) {
        AudioResource resource = repository.findById(id)
                .orElseThrow(() -> new AudioNotFoundException("Resource not found:" + id));
        return storage.download(resource.getBucket(), resource.getObjectKey());
    }

    public Integer deleteById(Long id) {
        AudioResource resource = repository.findById(id)
                .orElseThrow(() -> new AudioNotFoundException("Resource not found:" + id));
        storage.delete(resource.getBucket(), resource.getObjectKey());
        repository.deleteById(id);
        return id.intValue();
    }

    private static @NonNull String constructObjectKey() {
        return "resources/" + UUID.randomUUID() + ".mp3";
    }
}