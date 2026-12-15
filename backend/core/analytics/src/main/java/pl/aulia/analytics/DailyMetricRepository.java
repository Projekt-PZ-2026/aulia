package pl.aulia.analytics;

import org.springframework.data.jpa.repository.JpaRepository;

interface DailyMetricRepository extends JpaRepository<DailyMetric, DailyMetric.Id> {}
