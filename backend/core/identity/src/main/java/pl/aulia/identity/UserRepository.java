package pl.aulia.identity;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface UserRepository extends JpaRepository<User, UUID> {

  Optional<User> findByIdAndDeletedAtIsNull(UUID id);

  @Query("select u from User u where lower(u.email) = lower(:email) and u.deletedAt is null")
  Optional<User> findByEmailIgnoreCaseAndDeletedAtIsNull(@Param("email") String email);

  @Query(
      "select (count(u) > 0) from User u where lower(u.email) = lower(:email) and u.deletedAt is null")
  boolean existsByEmailIgnoreCaseAndDeletedAtIsNull(@Param("email") String email);
}
