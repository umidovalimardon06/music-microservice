package uz.songservice.application;

import java.util.List;
import java.util.Optional;
import uz.songservice.domain.Song;
import uz.songservice.domain.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import uz.songservice.application.exception.SongNotFoundException;

@Service
public class SongService {
    private final SongRepository repository;

    public SongService(SongRepository repository) {
        this.repository = repository;
    }

    public Song createSong(Song song) {
        Optional<Song> existingSong = repository.findByResourceId(song.getResourceId());
        if (existingSong.isPresent()) {
            return existingSong.get();
        }
        try {
            return repository.save(song);
        } catch (DataIntegrityViolationException exception) {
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