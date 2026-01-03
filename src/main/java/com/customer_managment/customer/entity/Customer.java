
package com.customer_managment.customer.entity;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "customer", uniqueConstraints = @UniqueConstraint(columnNames = "nic"))
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false, unique = true)
    private String nic;

    // Mobile numbers relationship
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    @JsonManagedReference  // stops recursion
    private List<MobileNumber> mobileNumbers;

    // Addresses relationship
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
    @JsonManagedReference  // stops recursion
    private List<Address> addresses;

    // Family head relationship (self-reference)
    @ManyToOne
    @JoinColumn(nullable = true)
    @JsonBackReference // prevents recursion in JSON
    private Customer familyHead;
}

