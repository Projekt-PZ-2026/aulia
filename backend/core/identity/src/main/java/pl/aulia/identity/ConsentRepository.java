package pl.aulia.identity;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ConsentRepository extends JpaRepository<Consent, UUID> {

  List<Consent> findAllByUserId(UUID userId);

  List<Consent> findAllByUserIdAndType(UUID userId, Consent.Type type);

  boolean existsByUserIdAndTypeAndRevokedAtIsNull(UUID userId, Consent.Type type);
}
