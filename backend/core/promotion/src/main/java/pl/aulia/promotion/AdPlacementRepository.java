package pl.aulia.promotion;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface AdPlacementRepository extends JpaRepository<AdPlacement, UUID> {}
