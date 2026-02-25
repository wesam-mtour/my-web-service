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
    @Query(value = " SELECT  ROW_NUMBER() OVER (ORDER BY SUM(total)) AS id ,customer_id,'' as product_name , '' as product_number, '' as receiver_name, 0 as quantity, 0 as sale_price, sum(total) as total , '' as note, max(date) as date FROM customer_goods group by customer_id order by total ;", nativeQuery = true)
    List<CustomerGoods> findAllByOrderByDateAsc();

    List<CustomerGoods> findByCustomerIdOrderByDateAsc(String customerId);

}