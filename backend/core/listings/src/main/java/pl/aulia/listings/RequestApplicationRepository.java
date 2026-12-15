package pl.aulia.listings;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface RequestApplicationRepository extends JpaRepository<RequestApplication, UUID> {}
