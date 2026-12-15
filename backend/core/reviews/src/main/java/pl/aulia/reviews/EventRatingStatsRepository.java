package pl.aulia.reviews;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface EventRatingStatsRepository extends JpaRepository<EventRatingStats, UUID> {}
