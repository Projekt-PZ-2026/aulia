package pl.aulia.identity;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ChildGuardianRepository extends JpaRepository<ChildGuardian, ChildGuardian.Id> {

  List<ChildGuardian> findAllByIdUserIdAndStatus(UUID userId, ChildGuardian.Status status);

  List<ChildGuardian> findAllByIdChildProfileId(UUID childProfileId);

  boolean existsByIdChildProfileIdAndIdUserIdAndStatus(
      UUID childProfileId, UUID userId, ChildGuardian.Status status);
}
