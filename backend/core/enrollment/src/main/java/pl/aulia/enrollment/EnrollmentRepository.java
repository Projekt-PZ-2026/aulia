package pl.aulia.enrollment;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {}
