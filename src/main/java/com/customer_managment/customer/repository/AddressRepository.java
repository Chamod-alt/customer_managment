package com.customer_managment.customer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.customer_managment.customer.entity.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    // custom queries if needed
}
