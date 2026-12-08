package uz.songservice.application;

import java.util.List;
import org.slf4j.Logger;
import java.util.Optional;
import org.slf4j.LoggerFactory;
import uz.songservice.domain.Song;
import uz.songservice.domain.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import uz.songservice.application.exception.SongNotFoundException;

@Service
public class SongService {
    private final SongRepository repository;
    private final Logger log = LoggerFactory.getLogger(SongService.class);

    public SongService(SongRepository repository) {
        this.repository = repository;
    }

    public Song createSong(Song song) {
        int resourceId = song.getResourceId();
        Optional<Song> existingSong = repository.findByResourceId(resourceId);
        if (existingSong.isPresent()) {
            log.debug("## Existing song metadata: resourceId={}, songMetadataId={}", resourceId, existingSong.get().getId());
            return existingSong.get();
        }
        try {
            Song savedSongMetadata = repository.save(song);
            log.info("## Song-metadata saved: resourceId={}, songMetadataId={}", song.getResourceId(), savedSongMetadata.getId());
            return savedSongMetadata;
        } catch (DataIntegrityViolationException exception) {
            log.debug("## Concurrent creation resolved.");
            return repository.findByResourceId(song.getResourceId()).orElseThrow(() -> exception);
        }
    }

    public Song getSong(Long id) {
        return repository.findById(id).orElseThrow(() -> new SongNotFoundException(id));
    }

    public List<Long> deleteSongs(List<Long> ids) {
        return repository.deleteByIds(ids);
    }
}