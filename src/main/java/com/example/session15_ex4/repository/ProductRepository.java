package com.example.session15_ex4.repository;

import com.example.session15_ex4.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Product p SET p.price = p.price - (p.price * :discount / 100.0) WHERE p.category = :category AND p.status = 'ACTIVE'")
    int applyBulkDiscount(@Param("category") String category, @Param("discount") Double discount);
}