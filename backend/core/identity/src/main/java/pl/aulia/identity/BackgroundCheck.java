package pl.aulia.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "background_checks")
class BackgroundCheck {

  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, updatable = false)
  private UUID userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private Status status = Status.PENDING;

  private UUID documentFileId;

  private LocalDate documentIssuedAt;

  @Column(nullable = false, updatable = false)
  private Instant submittedAt;

  private UUID reviewedBy;

  private Instant reviewedAt;

  private LocalDate validUntil;

  @Column(length = 255)
  private String rejectionReason;

  protected BackgroundCheck() {}

  BackgroundCheck(UUID userId) {
    this.userId = userId;
  }

  @PrePersist
  void onCreate() {
    if (submittedAt == null) {
      submittedAt = Instant.now();
    }
    if (status == null) {
      status = Status.PENDING;
    }
  }

  UUID getId() {
    return id;
  }

  UUID getUserId() {
    return userId;
  }

  Status getStatus() {
    return status;
  }

  void setStatus(Status status) {
    this.status = status;
  }

  UUID getDocumentFileId() {
    return documentFileId;
  }

  void setDocumentFileId(UUID documentFileId) {
    this.documentFileId = documentFileId;
  }

  LocalDate getDocumentIssuedAt() {
    return documentIssuedAt;
  }

  void setDocumentIssuedAt(LocalDate documentIssuedAt) {
    this.documentIssuedAt = documentIssuedAt;
  }

  Instant getSubmittedAt() {
    return submittedAt;
  }

  UUID getReviewedBy() {
    return reviewedBy;
  }

  void setReviewedBy(UUID reviewedBy) {
    this.reviewedBy = reviewedBy;
  }

  Instant getReviewedAt() {
    return reviewedAt;
  }

  void setReviewedAt(Instant reviewedAt) {
    this.reviewedAt = reviewedAt;
  }

  LocalDate getValidUntil() {
    return validUntil;
  }

  void setValidUntil(LocalDate validUntil) {
    this.validUntil = validUntil;
  }

  String getRejectionReason() {
    return rejectionReason;
  }

  void setRejectionReason(String rejectionReason) {
    this.rejectionReason = rejectionReason;
  }

  enum Status {
    PENDING,
    APPROVED,
    REJECTED,
    EXPIRED,
    REVOKED
  }
}
