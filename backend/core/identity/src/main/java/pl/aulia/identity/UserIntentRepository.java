package pl.aulia.identity;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface UserIntentRepository extends JpaRepository<UserIntent, UserIntent.Id> {

  List<UserIntent> findAllByIdUserIdOrderBySortOrderAsc(UUID userId);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("delete from UserIntent ui where ui.id.userId = :userId")
  void deleteAllByIdUserId(@Param("userId") UUID userId);
}
