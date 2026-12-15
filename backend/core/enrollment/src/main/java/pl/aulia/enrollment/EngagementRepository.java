package pl.aulia.enrollment;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface EngagementRepository extends JpaRepository<Engagement, UUID> {}
