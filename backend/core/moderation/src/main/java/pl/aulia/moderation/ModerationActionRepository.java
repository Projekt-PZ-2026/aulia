package pl.aulia.moderation;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ModerationActionRepository extends JpaRepository<ModerationAction, UUID> {}
