package com.customer_managment.customer.dto;

import com.customer_managment.customer.entity.Customer;
import com.customer_managment.customer.entity.MobileNumber;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MobileNumberDTO {

    private Long id;

    @NotBlank(message = "Mobile number is required")
    private String mobile;

    private Customer customer;

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    // Correct method to convert DTO to Entity
    public MobileNumber toEntity() {
        MobileNumber entity = new MobileNumber();
        entity.setId(this.id);
        entity.setMobile(this.mobile);
        entity.setCustomer(this.customer);
        return entity;
    }
}