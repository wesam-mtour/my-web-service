package com.parts.management.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.parts.management.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    boolean existsByProductName(String productName);

    List<Product> findByProductNameContainingIgnoreCaseOrProductNumberContainingIgnoreCase(String productName,
            String productNumber);

    boolean existsByProductNameAndIdNot(String productName, int id);

    @Query(value = " SELECT * FROM product  WHERE product_name ILIKE CONCAT('%', :q, '%') OR product_number ILIKE CONCAT('%', :q, '%') ORDER BY product_name  LIMIT 50  ", nativeQuery = true)
    List<Product> fastSearch(@Param("q") String q);

}
