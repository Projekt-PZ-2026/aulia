package pl.aulia.identity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ChildProfileRepository extends JpaRepository<ChildProfile, UUID> {

  Optional<ChildProfile> findByIdAndDeletedAtIsNull(UUID id);

  List<ChildProfile> findAllByCreatedByUserIdAndDeletedAtIsNull(UUID createdByUserId);

  @Query(
      "select cp from ChildProfile cp join ChildGuardian cg on cg.id.childProfileId = cp.id "
          + "where cg.id.userId = :userId and cg.status = :status and cp.deletedAt is null")
  List<ChildProfile> findAllByGuardianUserIdAndGuardianStatus(
      @Param("userId") UUID userId, @Param("status") ChildGuardian.Status status);
}
