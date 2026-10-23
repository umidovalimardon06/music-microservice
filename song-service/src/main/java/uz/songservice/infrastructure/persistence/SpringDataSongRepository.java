package uz.songservice.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import uz.songservice.infrastructure.persistence.entity.SongJpaEntity;

public interface SpringDataSongRepository extends JpaRepository<SongJpaEntity, Long> {
    Optional<SongJpaEntity> findByResourceId(int resourceId);
}