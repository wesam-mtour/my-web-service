package com.parts.management.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.parts.management.model.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {
    Customer findByName(String name);
}