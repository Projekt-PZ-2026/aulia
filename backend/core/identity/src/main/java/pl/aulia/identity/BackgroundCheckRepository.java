package pl.aulia.identity;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface BackgroundCheckRepository extends JpaRepository<BackgroundCheck, UUID> {}
