package com.customer_managment.customer.dto;


//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.NotNull;
//import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CustomerDTO {

    private String name;
    private String nic;
    private LocalDate dateOfBirth;

    // use NIC (consistent for Excel + Manual)
    private String familyHeadNic;

    private List<AddressDTO> addresses;
    private List<MobileNumberDTO> mobileNumbers;
}
