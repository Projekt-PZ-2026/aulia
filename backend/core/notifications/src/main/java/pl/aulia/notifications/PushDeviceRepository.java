package pl.aulia.notifications;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface PushDeviceRepository extends JpaRepository<PushDevice, UUID> {}
