package pl.aulia.identity;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ChildProfileRepository extends JpaRepository<ChildProfile, UUID> {}
