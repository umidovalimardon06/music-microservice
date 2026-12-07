package uz.resourceservice.application.port;

public interface ResourceMsgPublisher {
    void publishUploadedResourceId(Long resourceId);
}
