package uz.resourceservice.application.port.out;

public interface ContentHasher {
    String hashAudioContentBySha256(byte[] content);
}
