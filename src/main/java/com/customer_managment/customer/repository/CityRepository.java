package com.customer_managment.customer.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.customer_managment.customer.entity.City;
import com.customer_managment.customer.entity.Country;
import com.customer_managment.customer.entity.Customer;

public interface CityRepository extends JpaRepository<City, Long> {

    Optional<City> findByName(String name);
     

    Optional<Customer> findByNameAndCountry(String cityName, Country country);
}
