package com.customer_managment.customer.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.customer_managment.customer.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByNic(String nic);

     Optional<Customer> findByNic(String familyNic);
}

