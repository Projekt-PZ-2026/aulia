package pl.aulia.shared;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface AddressRepository extends JpaRepository<Address, UUID> {}
