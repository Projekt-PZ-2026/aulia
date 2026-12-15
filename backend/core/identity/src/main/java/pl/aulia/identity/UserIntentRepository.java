package pl.aulia.identity;

import org.springframework.data.jpa.repository.JpaRepository;

interface UserIntentRepository extends JpaRepository<UserIntent, UserIntent.Id> {}
