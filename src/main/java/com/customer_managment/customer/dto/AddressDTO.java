package com.customer_managment.customer.dto;


import lombok.Data;

@Data
public class AddressDTO {
    private String addressLine1;
    private String addressLine2;
    private String cityName;
    private String countryName;
}
