package pl.aulia.listings;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SchoolRequestDetailsRepository extends JpaRepository<SchoolRequestDetails, UUID> {}
