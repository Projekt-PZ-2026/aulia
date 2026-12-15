package pl.aulia.listings;

import org.springframework.data.jpa.repository.JpaRepository;

interface ListingImageRepository extends JpaRepository<ListingImage, ListingImage.Id> {}
