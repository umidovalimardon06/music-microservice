package uz.resourceservice.application;

import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import uz.resourceservice.application.port.out.AudioStorage;
import uz.resourceservice.application.port.out.ContentHasher;
import uz.resourceservice.domain.AudioResource;
import uz.resourceservice.domain.AudioResourceRepository;
import org.springframework.beans.factory.annotation.Value;
import uz.resourceservice.application.port.out.ResourceMsgPublisher;
import uz.resourceservice.application.exception.EmptyAudioException;
import uz.resourceservice.application.exception.AudioNotFoundException;

@Service
public class AudioService {
    private final String bucket;
    private final AudioStorage storage;
    private final ResourceMsgPublisher msgPublisher;
    private final AudioResourceRepository repository;
    private final ContentHasher contentHasher;

    public AudioService(
            AudioStorage storage,
            ContentHasher contentHasher,
            ResourceMsgPublisher msgPublisher,
            AudioResourceRepository repository,
            @Value("${storage.s3.bucket}") String bucket) {
        this.repository = repository;
        this.storage = storage;
        this.msgPublisher = msgPublisher;
        this.bucket = bucket;
        this.contentHasher = contentHasher;
    }

    public AudioResource upload(byte[] audio) {
        if (audio == null || audio.length == 0) throw new EmptyAudioException("Audio must not be empty");

        String hash = contentHasher.hashAudioContentBySha256(audio);
        Optional<AudioResource> byContentHash = repository.findByContentHash(hash);
        if (byContentHash.isPresent()) return byContentHash.get();

        String objectKey = constructObjectKey();
        AudioResource resourceObject = AudioResource.createAudioResource(bucket, objectKey, audio.length, hash);
        AudioResource savedResource = repository.save(resourceObject);

        storage.upload(bucket,objectKey,audio);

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