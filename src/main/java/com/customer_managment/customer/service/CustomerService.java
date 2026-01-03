



package com.customer_managment.customer.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.customer_managment.customer.entity.*;
import com.customer_managment.customer.repository.*;
import java.util.List;

@Service
public class CustomerService {

    @Autowired private CustomerRepository customerRepo;
    @Autowired private CityRepository cityRepo;
    @Autowired private CountryRepository countryRepo;

    @Transactional
    public Customer save(Customer customerRequest) {
        // 1. NIC check eka
        if (customerRepo.existsByNic(customerRequest.getNic())) {
            throw new RuntimeException("NIC already exists: " + customerRequest.getNic());
        }

        Customer customer = new Customer();
        customer.setName(customerRequest.getName());
        customer.setNic(customerRequest.getNic());
        customer.setDateOfBirth(customerRequest.getDateOfBirth());

        // 2. Family Head set kireema
        if (customerRequest.getFamilyHead() != null && customerRequest.getFamilyHead().getNic() != null) {
            customerRepo.findByNic(customerRequest.getFamilyHead().getNic())
                .ifPresent(customer::setFamilyHead);
        }

        // 3. Addresses saha City auto-save logic
        if (customerRequest.getAddresses() != null) {
            List<Address> addresses = customerRequest.getAddresses().stream().map(a -> {
                Address address = new Address();
                address.setAddressLine1(a.getAddressLine1());
                address.setAddressLine2(a.getAddressLine2());

                // City nathnam save karanna
                City city = cityRepo.findByName(a.getCity().getName())
                    .orElseGet(() -> {
                        City newCity = new City();
                        newCity.setName(a.getCity().getName());
                        return cityRepo.save(newCity); 
                    });

                // Country nathnam save karanna
                Country country = countryRepo.findByName(a.getCountry().getName())
                    .orElseGet(() -> {
                        Country newCountry = new Country();
                        newCountry.setName(a.getCountry().getName());
                        return countryRepo.save(newCountry);
                    });

                address.setCity(city);
                address.setCountry(country);
                address.setCustomer(customer);
                return address;
            }).toList();
            customer.setAddresses(addresses);
        }

        // 4. Mobile numbers
        if (customerRequest.getMobileNumbers() != null) {
            customerRequest.getMobileNumbers().forEach(m -> m.setCustomer(customer));
            customer.setMobileNumbers(customerRequest.getMobileNumbers());
        }

        return customerRepo.save(customer);
    }

   
    //


        //  GET ALL customers
    public List<Customer> findAll() {
        return customerRepo.findAll();
    }

    //  GET customer by id
    public Customer findById(Long id) {
        return customerRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
    }

     // UPDATE
    @Transactional
    public Customer update(Long id, Customer req) {
        Customer customer = findById(id);

        customer.setName(req.getName());
        customer.setDateOfBirth(req.getDateOfBirth());

        return customerRepo.save(customer);
    }

    // DELETE
    public void delete(Long id) {
        customerRepo.deleteById(id);
    }
}

