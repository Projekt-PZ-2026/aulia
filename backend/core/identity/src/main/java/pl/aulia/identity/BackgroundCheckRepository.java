package pl.aulia.identity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface BackgroundCheckRepository extends JpaRepository<BackgroundCheck, UUID> {

  List<BackgroundCheck> findAllByUserIdOrderBySubmittedAtDesc(UUID userId);

  Optional<BackgroundCheck> findFirstByUserIdAndStatusOrderBySubmittedAtDesc(
      UUID userId, BackgroundCheck.Status status);

  boolean existsByUserIdAndStatus(UUID userId, BackgroundCheck.Status status);
}
