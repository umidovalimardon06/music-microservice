package uz.resourceservice.application.port.out;

public interface ResourceMsgPublisher {
    void publishUploadedResourceId(Long resourceId);
}
