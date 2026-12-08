package uz.resourceservice.infrasructure.hashing;

import java.util.HexFormat;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Component;
import uz.resourceservice.application.port.out.ContentHasher;

@Component
public class Sha256ContentHasher implements ContentHasher {
    @Override
    public String hashAudioContentBySha256(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content);
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e){
            throw new IllegalStateException("SHA-256 is unavailable");
        }
    }
}