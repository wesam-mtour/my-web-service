package com.parts.management.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.parts.management.model.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    // Customer findById(int id);

    Customer findByName(String name);

}