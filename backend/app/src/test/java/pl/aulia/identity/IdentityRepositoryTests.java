package pl.aulia.identity;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Transactional
class IdentityRepositoryTests {

  @ServiceConnection
  static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19.0-alpine");

  @Autowired Environment environment;
  @Autowired EntityManager entityManager;
  @Autowired UserRepository userRepository;
  @Autowired UserIntentRepository userIntentRepository;
  @Autowired RefreshTokenRepository refreshTokenRepository;
  @Autowired ConsentRepository consentRepository;
  @Autowired ChildProfileRepository childProfileRepository;
  @Autowired ChildGuardianRepository childGuardianRepository;
  @Autowired BackgroundCheckRepository backgroundCheckRepository;

  @Test
  void validatesSchemaWithDdlAutoValidate() {
    assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
  }

  @Test
  void persistsAndQueriesAllIdentityEntities() {
    User user =
        new User(
            "Anna.Kowalska@example.com",
            "$argon2id$v=19$m=65536,t=3,p=1$hash",
            "Anna",
            "Kowalska",
            LocalDate.of(1990, 5, 15));
    user.setDisplayName("Anna K.");
    user.setPhone("+48600100200");
    user.setBio("Parent looking for activities");
    user.setCity("Kraków");
    user.setDefaultAreaLat(new BigDecimal("50.06"));
    user.setDefaultAreaLon(new BigDecimal("19.94"));
    user.setTotpSecretEnc(new byte[] {1, 2, 3});
    user = userRepository.saveAndFlush(user);

    UserIntent secondIntent = new UserIntent(user.getId(), UserIntent.Intent.FOR_MYSELF, (short) 2);
    UserIntent firstIntent = new UserIntent(user.getId(), UserIntent.Intent.FOR_CHILD, (short) 1);
    userIntentRepository.saveAllAndFlush(List.of(secondIntent, firstIntent));

    String tokenHash = "a".repeat(64);
    RefreshToken refreshToken =
        refreshTokenRepository.saveAndFlush(
            new RefreshToken(
                user.getId(), tokenHash, "Pixel 9", Instant.now().plus(30, ChronoUnit.DAYS)));

    Consent termsConsent =
        consentRepository.saveAndFlush(new Consent(user.getId(), Consent.Type.TERMS, "2026-01"));
    consentRepository.saveAndFlush(
        new Consent(user.getId(), Consent.Type.PRIVACY_POLICY, "2026-01"));

    ChildProfile child = new ChildProfile("Jan", (short) 2016, user.getId());
    child.setLastName("Kowalski");
    child.setBirthMonth((short) 5);
    child.setNotesForOrganizer("Allergic to peanuts");
    child = childProfileRepository.saveAndFlush(child);

    ChildGuardian guardian =
        childGuardianRepository.saveAndFlush(
            new ChildGuardian(child.getId(), user.getId(), ChildGuardian.Relation.PARENT));

    BackgroundCheck check = new BackgroundCheck(user.getId());
    check.setDocumentIssuedAt(LocalDate.of(2026, 1, 10));
    check.setReviewedBy(user.getId());
    check.setReviewedAt(Instant.now());
    check.setValidUntil(LocalDate.of(2027, 1, 10));
    check.setStatus(BackgroundCheck.Status.APPROVED);
    check = backgroundCheckRepository.saveAndFlush(check);

    entityManager.clear();

    assertThat(
            userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull("ANNA.KOWALSKA@EXAMPLE.COM"))
        .isTrue();
    User loadedUser =
        userRepository
            .findByEmailIgnoreCaseAndDeletedAtIsNull("anna.kowalska@example.com")
            .orElseThrow();
    assertThat(userRepository.findByIdAndDeletedAtIsNull(user.getId())).isPresent();
    assertThat(loadedUser.getId()).isEqualTo(user.getId());
    assertThat(loadedUser.getPlatformRole()).isEqualTo(User.PlatformRole.USER);
    assertThat(loadedUser.getStatus()).isEqualTo(User.Status.PENDING_EMAIL);
    assertThat(loadedUser.getDefaultAreaLat()).isEqualByComparingTo("50.06");
    assertThat(loadedUser.getDefaultAreaLon()).isEqualByComparingTo("19.94");
    assertThat(loadedUser.getCreatedAt()).isNotNull();
    assertThat(loadedUser.getUpdatedAt()).isNotNull();

    List<UserIntent> intents =
        userIntentRepository.findAllByIdUserIdOrderBySortOrderAsc(user.getId());
    assertThat(intents)
        .extracting(intent -> intent.getId().intent())
        .containsExactly(UserIntent.Intent.FOR_CHILD, UserIntent.Intent.FOR_MYSELF);

    RefreshToken loadedToken = refreshTokenRepository.findByTokenHash(tokenHash).orElseThrow();
    assertThat(loadedToken.getId()).isEqualTo(refreshToken.getId());
    assertThat(refreshTokenRepository.findAllByUserIdAndRevokedAtIsNull(user.getId())).hasSize(1);

    assertThat(consentRepository.findAllByUserId(user.getId())).hasSize(2);
    assertThat(consentRepository.findAllByUserIdAndType(user.getId(), Consent.Type.TERMS))
        .extracting(Consent::getId)
        .containsExactly(termsConsent.getId());
    assertThat(
            consentRepository.existsByUserIdAndTypeAndRevokedAtIsNull(
                user.getId(), Consent.Type.TERMS))
        .isTrue();

    assertThat(childProfileRepository.findByIdAndDeletedAtIsNull(child.getId())).isPresent();
    assertThat(childProfileRepository.findAllByCreatedByUserIdAndDeletedAtIsNull(user.getId()))
        .extracting(ChildProfile::getId)
        .containsExactly(child.getId());

    assertThat(
            childGuardianRepository.findAllByIdUserIdAndStatus(
                user.getId(), ChildGuardian.Status.ACTIVE))
        .extracting(ChildGuardian::getId)
        .containsExactly(guardian.getId());
    assertThat(childGuardianRepository.findAllByIdChildProfileId(child.getId())).hasSize(1);
    assertThat(
            childGuardianRepository.existsByIdChildProfileIdAndIdUserIdAndStatus(
                child.getId(), user.getId(), ChildGuardian.Status.ACTIVE))
        .isTrue();

    assertThat(backgroundCheckRepository.findAllByUserIdOrderBySubmittedAtDesc(user.getId()))
        .extracting(BackgroundCheck::getId)
        .containsExactly(check.getId());
    assertThat(
            backgroundCheckRepository.findFirstByUserIdAndStatusOrderBySubmittedAtDesc(
                user.getId(), BackgroundCheck.Status.APPROVED))
        .isPresent();
    assertThat(
            backgroundCheckRepository.existsByUserIdAndStatus(
                user.getId(), BackgroundCheck.Status.APPROVED))
        .isTrue();
  }

  @Test
  void supportsSoftDeleteIntentReplacementMultipleGuardiansAndTokenRevocation() {
    User firstGuardian =
        userRepository.saveAndFlush(
            new User(
                "parent1@example.com",
                "$argon2id$v=19$m=65536,t=3,p=1$hash",
                "Piotr",
                "Wiśniewski",
                LocalDate.of(1985, 7, 10)));
    User secondGuardian =
        userRepository.saveAndFlush(
            new User(
                "parent2@example.com",
                "$argon2id$v=19$m=65536,t=3,p=1$hash",
                "Marta",
                "Wiśniewska",
                LocalDate.of(1987, 11, 22)));

    userIntentRepository.saveAllAndFlush(
        List.of(
            new UserIntent(firstGuardian.getId(), UserIntent.Intent.FOR_CHILD, (short) 0),
            new UserIntent(firstGuardian.getId(), UserIntent.Intent.FOR_MYSELF, (short) 1)));

    userIntentRepository.deleteAllByIdUserId(firstGuardian.getId());
    userIntentRepository.saveAllAndFlush(
        List.of(
            new UserIntent(firstGuardian.getId(), UserIntent.Intent.FOR_CHILD, (short) 0),
            new UserIntent(firstGuardian.getId(), UserIntent.Intent.TEACHING, (short) 1)));

    assertThat(userIntentRepository.findAllByIdUserIdOrderBySortOrderAsc(firstGuardian.getId()))
        .extracting(intent -> intent.getId().intent())
        .containsExactly(UserIntent.Intent.FOR_CHILD, UserIntent.Intent.TEACHING);

    ChildProfile child =
        childProfileRepository.saveAndFlush(
            new ChildProfile("Maja", (short) 2017, firstGuardian.getId()));
    childGuardianRepository.saveAndFlush(
        new ChildGuardian(child.getId(), firstGuardian.getId(), ChildGuardian.Relation.PARENT));
    ChildGuardian secondLink =
        new ChildGuardian(
            child.getId(), secondGuardian.getId(), ChildGuardian.Relation.LEGAL_GUARDIAN);
    secondLink.setStatus(ChildGuardian.Status.ACTIVE);
    childGuardianRepository.saveAndFlush(secondLink);
    entityManager.clear();

    assertThat(
            childProfileRepository.findAllByGuardianUserIdAndGuardianStatus(
                secondGuardian.getId(), ChildGuardian.Status.ACTIVE))
        .extracting(ChildProfile::getId)
        .containsExactly(child.getId());

    Instant expiry = Instant.now().plus(30, ChronoUnit.DAYS);
    RefreshToken webToken =
        refreshTokenRepository.saveAndFlush(
            new RefreshToken(firstGuardian.getId(), "1".repeat(64), "Web", expiry));
    refreshTokenRepository.saveAndFlush(
        new RefreshToken(firstGuardian.getId(), "2".repeat(64), "Mobile", expiry));
    int revokedCount =
        refreshTokenRepository.revokeAllActiveByUserId(firstGuardian.getId(), Instant.now());

    assertThat(revokedCount).isEqualTo(2);
    assertThat(refreshTokenRepository.findById(webToken.getId()).orElseThrow().getRevokedAt())
        .isNotNull();
    assertThat(refreshTokenRepository.findAllByUserIdAndRevokedAtIsNull(firstGuardian.getId()))
        .isEmpty();

    User toDelete = userRepository.findById(firstGuardian.getId()).orElseThrow();
    toDelete.setStatus(User.Status.DELETED);
    toDelete.setDeletedAt(Instant.now());
    userRepository.saveAndFlush(toDelete);
    entityManager.clear();

    assertThat(userRepository.existsByEmailIgnoreCaseAndDeletedAtIsNull("parent1@example.com"))
        .isFalse();
    assertThat(userRepository.findByIdAndDeletedAtIsNull(firstGuardian.getId())).isEmpty();

    User recreated =
        userRepository.saveAndFlush(
            new User(
                "PARENT1@example.com",
                "$argon2id$v=19$m=65536,t=3,p=1$newhash",
                "Piotr",
                "Nowy",
                LocalDate.of(1992, 2, 14)));
    assertThat(recreated.getId()).isNotEqualTo(firstGuardian.getId());
  }

  @Test
  void persistsAllEnumValuesMatchingDatabaseConstraints() {
    User user =
        userRepository.saveAndFlush(
            new User(
                "enums@example.com",
                "$argon2id$v=19$m=65536,t=3,p=1$hash",
                "Jan",
                "Nowak",
                LocalDate.of(1988, 3, 20)));

    for (User.PlatformRole role : User.PlatformRole.values()) {
      user.setPlatformRole(role);
      userRepository.saveAndFlush(user);
    }

    for (User.Status status : User.Status.values()) {
      user.setStatus(status);
      userRepository.saveAndFlush(user);
    }

    short order = 0;
    for (UserIntent.Intent intent : UserIntent.Intent.values()) {
      userIntentRepository.saveAndFlush(new UserIntent(user.getId(), intent, order++));
    }

    for (Consent.Type type : Consent.Type.values()) {
      consentRepository.saveAndFlush(new Consent(user.getId(), type, "2026-01"));
    }

    ChildProfile child =
        childProfileRepository.saveAndFlush(new ChildProfile("Zofia", (short) 2018, user.getId()));
    ChildGuardian guardian =
        childGuardianRepository.saveAndFlush(
            new ChildGuardian(child.getId(), user.getId(), ChildGuardian.Relation.PARENT));

    for (ChildGuardian.Relation relation : ChildGuardian.Relation.values()) {
      guardian.setRelation(relation);
      childGuardianRepository.saveAndFlush(guardian);
    }

    for (ChildGuardian.Status status : ChildGuardian.Status.values()) {
      guardian.setStatus(status);
      childGuardianRepository.saveAndFlush(guardian);
    }

    for (BackgroundCheck.Status status : BackgroundCheck.Status.values()) {
      BackgroundCheck check = new BackgroundCheck(user.getId());
      check.setStatus(status);
      backgroundCheckRepository.saveAndFlush(check);
    }

    assertThat(userIntentRepository.findAllByIdUserIdOrderBySortOrderAsc(user.getId()))
        .hasSize(UserIntent.Intent.values().length);
    assertThat(consentRepository.findAllByUserId(user.getId()))
        .hasSize(Consent.Type.values().length);
    assertThat(backgroundCheckRepository.findAllByUserIdOrderBySubmittedAtDesc(user.getId()))
        .hasSize(BackgroundCheck.Status.values().length);
  }
}
