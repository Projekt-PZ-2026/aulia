package pl.aulia.moderation;

import org.springframework.data.jpa.repository.JpaRepository;

interface AuditLogEntryRepository extends JpaRepository<AuditLogEntry, Long> {}
