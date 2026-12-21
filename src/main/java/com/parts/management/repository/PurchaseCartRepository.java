package com.parts.management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.parts.management.model.PurchaseCart;

import java.util.List;

@Repository
public interface PurchaseCartRepository extends JpaRepository<PurchaseCart, Long> {

    boolean existsByProductId(int productId);

    @Query("""
                SELECT pc
                FROM PurchaseCart pc
                JOIN FETCH pc.product
                ORDER BY pc.addedDate DESC
            """)
    List<PurchaseCart> findAllWithProducts();
}