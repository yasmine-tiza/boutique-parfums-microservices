package org.microservices.productservice.repository;

import org.microservices.productservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Product p SET p.quantiteStock = p.quantiteStock - :quantite " +
            "WHERE p.id = :id AND p.quantiteStock >= :quantite")
    int decrementerStock(@Param("id") Long id, @Param("quantite") int quantite);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Product p SET p.quantiteStock = p.quantiteStock + :quantite " +
            "WHERE p.id = :id")
    int incrementerStock(@Param("id") Long id, @Param("quantite") int quantite);
}

