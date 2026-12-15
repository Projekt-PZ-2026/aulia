package pl.aulia.identity;

import org.springframework.data.jpa.repository.JpaRepository;

interface ChildGuardianRepository extends JpaRepository<ChildGuardian, ChildGuardian.Id> {}
