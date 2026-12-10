package org.microservices.favoriteservice.repository;

import org.microservices.favoriteservice.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByCustomerId(Long customerId);

    boolean existsByCustomerIdAndProductId(Long customerId, Long productId);

    Optional<Favorite> findByCustomerIdAndProductId(Long customerId, Long productId);
}