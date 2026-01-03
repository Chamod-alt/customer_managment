package com.customer_managment.customer.service;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Optional;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.customer_managment.customer.entity.*;
import com.customer_managment.customer.repository.*;

@Service
@Transactional
public class CustomerBulkService {

    @Autowired private CustomerRepository customerRepo;
    @Autowired private AddressRepository addressRepo;
    @Autowired private MobileNumberRepository mobileRepo;
    //@Autowired private CityRepository cityRepo;
    @Autowired private CountryRepository countryRepo;

    // ---------------- Utils ----------------
    private String getCellString(Cell cell) {
        if (cell == null) return null;

        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC: return String.valueOf((long)cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default: return null;
        }
    }

    private LocalDate parseDate(Cell cell) {
        if (cell == null) return null;

        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toLocalDate();
                }
                return DateUtil.getJavaDate(cell.getNumericCellValue())
                        .toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            }
            if (cell.getCellType() == CellType.STRING) {
                String value = cell.getStringCellValue().trim();
                if (value.isEmpty()) return null;

                String[] patterns = {"M/d/yyyy", "MM/dd/yyyy", "yyyy-MM-dd"};
                for (String p : patterns) {
                    try {
                        return LocalDate.parse(value, DateTimeFormatter.ofPattern(p));
                    } catch (DateTimeParseException ignored) {}
                }
            }
        } catch (Exception ignored) {}

        return null;
    }

    // ---------------- Upload Excel ----------------
    public void uploadExcel(InputStream is) throws Exception {
        Workbook workbook = new XSSFWorkbook(is);
        Sheet sheet = workbook.getSheetAt(0);

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue; // skip header

            // ---------------- Read Excel columns ----------------
            String name        = getCellString(row.getCell(0));
            String nic         = getCellString(row.getCell(1));
            LocalDate dob      = parseDate(row.getCell(2));
            String familyNic   = getCellString(row.getCell(3));
            String mobile      = getCellString(row.getCell(4));
            String addr1       = getCellString(row.getCell(5));
            String addr2       = getCellString(row.getCell(6));
            String cityName    = getCellString(row.getCell(7));
            String countryName = getCellString(row.getCell(8));

            // ---------------- Validation ----------------
            if (name == null || nic == null || dob == null) {
                System.out.println(" Skipped row " + (row.getRowNum()+1) + ": missing mandatory fields");
                continue;
            }

            if (customerRepo.existsByNic(nic)) {
                System.out.println("⚠ Skipped row " + (row.getRowNum()+1) + ": duplicate NIC " + nic);
                continue;
            }

            // ---------------- Customer ----------------
            Customer customer = new Customer();
            customer.setName(name);
            customer.setNic(nic);
            customer.setDateOfBirth(dob);

            if (familyNic != null && !familyNic.isEmpty()) {
                customerRepo.findByNic(familyNic)
                        .ifPresent(customer::setFamilyHead);
            }

            customerRepo.save(customer);

            // ---------------- Country ----------------
            Country country = null;
            if (countryName != null && !countryName.isEmpty()) {
                country = countryRepo.findByName(countryName)
                        .orElseGet(() -> {
                            Country c = new Country();
                            c.setName(countryName);
                            return countryRepo.save(c);
                        });
            }

            // ---------------- City ----------------
            /* 
            City city = null;
            if (cityName != null && !cityName.isEmpty() && country != null) {
                city = cityRepo.findByNameAndCountry(cityName, country)
                        .orElseGet(() -> {
                            City c = new City();
                            c.setName(cityName);
                            c.setCountry(country);
                            return cityRepo.save(c);
                        });
            }

            */

            // ---------------- Address ----------------
            if (addr1 != null && !addr1.isEmpty()) {
                Address address = new Address();
                address.setAddressLine1(addr1);
                address.setAddressLine2(addr2);
                //address.setCity(city);
                address.setCountry(country);
                address.setCustomer(customer);
                addressRepo.save(address);
            }

            // ---------------- Mobile ----------------
            if (mobile != null && !mobile.isEmpty()) {
                MobileNumber m = new MobileNumber();
                m.setMobile(mobile);
                m.setCustomer(customer);
                mobileRepo.save(m);
            }

            System.out.println("Saved customer: " + name);
        }

        workbook.close();
    }
}




