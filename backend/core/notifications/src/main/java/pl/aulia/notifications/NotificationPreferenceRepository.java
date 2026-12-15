package pl.aulia.notifications;

import org.springframework.data.jpa.repository.JpaRepository;

interface NotificationPreferenceRepository
    extends JpaRepository<NotificationPreference, NotificationPreference.Id> {}
