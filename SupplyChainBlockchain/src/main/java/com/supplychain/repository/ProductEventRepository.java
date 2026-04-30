package com.supplychain.repository;

import com.supplychain.model.ProductEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductEventRepository extends JpaRepository<ProductEvent, Long> {
    // Crucial: This allows the search function to work
    List<ProductEvent> findByProductId(String productId);
}
