package pl.aulia.listings;

import org.springframework.data.jpa.repository.JpaRepository;

interface FavoriteRepository extends JpaRepository<Favorite, Favorite.Id> {}
