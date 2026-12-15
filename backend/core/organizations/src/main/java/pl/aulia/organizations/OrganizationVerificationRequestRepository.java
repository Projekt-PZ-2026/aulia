package pl.aulia.organizations;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface OrganizationVerificationRequestRepository
    extends JpaRepository<OrganizationVerificationRequest, UUID> {}
