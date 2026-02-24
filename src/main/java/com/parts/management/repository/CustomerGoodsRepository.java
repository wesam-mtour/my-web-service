package com.parts.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.parts.management.model.CustomerGoods;

@Repository
public interface CustomerGoodsRepository extends JpaRepository<CustomerGoods, Integer> {

    // List<CustomerGoods> findByCustomerCustomerId(int customerId);
    @Query(value = " SELECT * FROM customer_goods WHERE 1 = 0; ", nativeQuery = true)
    List<CustomerGoods> findAllByOrderByDateAsc();

    List<CustomerGoods> findByCustomerIdOrderByDateAsc(String customerId);

}