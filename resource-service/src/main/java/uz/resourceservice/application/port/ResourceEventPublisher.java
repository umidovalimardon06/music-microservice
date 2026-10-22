package uz.resourceservice.application.port;

public interface ResourceEventPublisher {
    void publishUploaded(Long resourceId);
}
