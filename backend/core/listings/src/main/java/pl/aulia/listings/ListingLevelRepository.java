package pl.aulia.listings;

import org.springframework.data.jpa.repository.JpaRepository;

interface ListingLevelRepository extends JpaRepository<ListingLevel, ListingLevel.Id> {}
