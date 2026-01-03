package com.customer_managment.customer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.customer_managment.customer.service.CustomerBulkService;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:3000")
public class CustomerBulkController {

    @Autowired
    private CustomerBulkService service;

    @PostMapping("/bulk-upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file) {
        try {
            service.uploadExcel(file.getInputStream());
            return ResponseEntity.ok("Bulk upload started successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
