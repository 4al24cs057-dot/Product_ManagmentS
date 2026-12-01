package com.example.productmanagement.repository;

import com.example.productmanagement.entity.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Products whose price is >= minPrice
    List<Product> findByPriceGreaterThanEqual(BigDecimal minPrice);

    // Products of a category (case-insensitive)
    List<Product> findByCategoryIgnoreCase(String category);

    // Top-N products by quantity (N comes from PageRequest.of(0, limit))
    @Query("SELECT p FROM Product p ORDER BY p.quantity DESC, p.productId ASC")
    List<Product> findTopNByOrderByQuantityDesc(Pageable pageable);
}
