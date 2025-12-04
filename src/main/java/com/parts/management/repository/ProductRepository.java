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

    // @Query(value = "SELECT * FROM product where product_name=:productName",
    // nativeQuery = true)
    // List<Product> findExactName(String productName);

    // @Query(value = "SELECT * FROM product where product_number=:productNumber",
    // nativeQuery = true)
    // List<Product> findExactNumber(String productNumber);

    // @Query("SELECT p FROM Product p WHERE LOWER(p.productName) LIKE
    // LOWER(CONCAT('%', :search, '%')) or LOWER(p.productNumber) LIKE
    // LOWER(CONCAT('%', :search, '%'))")
    // Page<Product> searchProducts(@Param("search") String search, Pageable
    // pageable);

    boolean existsByProductName(String productName);

    List<Product> findByProductNameContainingIgnoreCaseOrProductNumberContainingIgnoreCase(String productName,
            String productNumber);

    boolean existsByProductNameAndIdNot(String productName, int id);

    @Query(value = " SELECT * FROM product  WHERE product_name ILIKE CONCAT('%', :q, '%') OR product_number ILIKE CONCAT('%', :q, '%') ORDER BY product_name  LIMIT 50  ", nativeQuery = true)
    List<Product> fastSearch(@Param("q") String q);

}
