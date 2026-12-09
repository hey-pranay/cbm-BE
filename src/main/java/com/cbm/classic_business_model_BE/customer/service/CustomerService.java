package com.cbm.classic_business_model_BE.customer.service;

import com.cbm.classic_business_model_BE.customer.entity.Customer;
import com.cbm.classic_business_model_BE.customer.dto.SalesRepresentativeDto;
import com.cbm.classic_business_model_BE.customer.repository.CustomerRepository;
import com.cbm.classic_business_model_BE.employee.repository.EmployeeRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;

import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final TransactionTemplate createTransaction;
    private static final int MAX_CREATE_ATTEMPTS = 5;

    @PersistenceContext
    private EntityManager entityManager;

    public CustomerService(
            CustomerRepository customerRepository,
            EmployeeRepository employeeRepository,
            PlatformTransactionManager transactionManager) {

        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.createTransaction = new TransactionTemplate(transactionManager);
        this.createTransaction.setPropagationBehavior(
                TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Transactional(readOnly = true)
    public List<SalesRepresentativeDto> getSalesRepresentatives() {
        return employeeRepository.findAll(
                        Sort.by("firstName", "lastName", "employeeNumber"))
                .stream()
                .map(employee -> new SalesRepresentativeDto(
                        employee.getEmployeeNumber(),
                        employee.getFirstName() + " " + employee.getLastName()))
                .toList();
    }

    public Page<Customer> getAllCustomers(int page) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative");
        }

        Pageable pageable = PageRequest.of(
                page,
                10,
                Sort.by("customerNumber").ascending()
        );

        return customerRepository.findAll(pageable);
    }

    public Optional<Customer> getCustomerById(Integer id) {
        return customerRepository.findById(id);
    }

    public List<Customer> searchCustomers(String name) {

        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search name cannot be empty");
        }

        return customerRepository
                .findByCustomerNameContainingIgnoreCase(name.trim());
    }

    public List<Customer> getCustomersByCountry(String country) {

        if (country == null || country.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Country cannot be empty");
        }

        return customerRepository
                .findByCountryContainingIgnoreCase(country.trim());
    }

    public List<Customer> getCustomersByCity(String city) {

        if (city == null || city.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "City cannot be empty");
        }

        return customerRepository
                .findByCityContainingIgnoreCase(city.trim());
    }

    public Customer createCustomer(Customer customer) {

        if (customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer details are required");
        }

        for (int attempt = 1; attempt <= MAX_CREATE_ATTEMPTS; attempt++) {
            try {
                return createTransaction.execute(status -> {
                    int highestNumber = customerRepository
                            .findFirstByOrderByCustomerNumberDesc()
                            .map(Customer::getCustomerNumber)
                            .orElse(0);

                    if (highestNumber == Integer.MAX_VALUE) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "No further customer numbers are available");
                    }

                    Customer newCustomer = new Customer();
                    BeanUtils.copyProperties(customer, newCustomer, "customerNumber");
                    newCustomer.setCustomerNumber(Math.max(0, highestNumber) + 1);

                    validateCustomer(newCustomer);
                    entityManager.persist(newCustomer);
                    entityManager.flush();
                    return newCustomer;
                });
            } catch (RuntimeException ex) {
                if (hasMySqlErrorCode(ex, 1062)) {
                    if (attempt == MAX_CREATE_ATTEMPTS) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Unable to allocate a customer number. Please retry.", ex);
                    }
                    continue;
                }

                if (hasMySqlErrorCode(ex, 1452)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid sales representative number", ex);
                }

                throw ex;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Unable to allocate a customer number. Please retry.");
    }

    @Transactional
    public Customer updateCustomer(Integer id, Customer customer) {

        if (id == null || id <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer number must be positive");
        }

        Customer existingCustomer =
                customerRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Customer not found with ID: " + id));

        if (customer == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer details are required");
        }

        if (customer.getCustomerNumber() != null
                && !customer.getCustomerNumber().equals(id)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer number cannot be changed");
        }

        customer.setCustomerNumber(id);

        validateCustomer(customer);

        existingCustomer.setCustomerName(
                customer.getCustomerName());

        existingCustomer.setContactFirstName(
                customer.getContactFirstName());

        existingCustomer.setContactLastName(
                customer.getContactLastName());

        existingCustomer.setPhone(
                customer.getPhone());

        existingCustomer.setAddressLine1(
                customer.getAddressLine1());

        existingCustomer.setAddressLine2(
                customer.getAddressLine2());

        existingCustomer.setCity(
                customer.getCity());

        existingCustomer.setState(
                customer.getState());

        existingCustomer.setPostalCode(
                customer.getPostalCode());

        existingCustomer.setCountry(
                customer.getCountry());

        existingCustomer.setSalesRepEmployeeNumber(
                customer.getSalesRepEmployeeNumber());

        existingCustomer.setCreditLimit(
                customer.getCreditLimit());

        try {

            entityManager.flush();

            return existingCustomer;

        } catch (PersistenceException ex) {

            if (hasMySqlErrorCode(ex, 1452)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid sales representative number",
                        ex);
            }

            throw ex;
        }
    }

    private void validateCustomer(Customer customer) {

        if (customer == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer details are required");
        }

        if (customer.getCustomerNumber() == null
                || customer.getCustomerNumber() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer number must be positive");
        }

        normalizeCustomer(customer);

        validateRequiredField(
                customer.getCustomerName(),
                "Customer name", 50);

        validateMeaningfulText(
                customer.getCustomerName(),
                "Customer name");

        validateRequiredField(
                customer.getContactFirstName(),
                "Contact first name", 50);

        validatePersonName(
                customer.getContactFirstName(),
                "Contact first name");

        validateRequiredField(
                customer.getContactLastName(),
                "Contact last name", 50);

        validatePersonName(
                customer.getContactLastName(),
                "Contact last name");

        validateRequiredField(
                customer.getPhone(),
                "Phone", 50);

        validatePhone(customer.getPhone());

        validateRequiredField(
                customer.getAddressLine1(),
                "Address line 1", 50);

        validateMeaningfulText(
                customer.getAddressLine1(),
                "Address line 1");

        validateOptionalField(
                customer.getAddressLine2(),
                "Address line 2", 50);

        if (customer.getAddressLine2() != null) {

            validateMeaningfulText(
                    customer.getAddressLine2(),
                    "Address line 2");
        }

        validateRequiredField(
                customer.getCity(),
                "City", 50);

        validateLocation(
                customer.getCity(),
                "City");

        validateOptionalField(
                customer.getState(),
                "State", 50);

        if (customer.getState() != null) {

            validateLocation(
                    customer.getState(),
                    "State");
        }

        validateRequiredField(
                customer.getCountry(),
                "Country", 50);

        validatePersonName(
                customer.getCountry(),
                "Country");

        validateOptionalField(
                customer.getPostalCode(),
                "Postal code", 15);

        if (customer.getPostalCode() != null) {

            validatePostalCode(
                    customer.getPostalCode());
        }

        validateCreditLimit(
                customer.getCreditLimit());

        validateSalesRepresentative(
                customer.getSalesRepEmployeeNumber());
    }

    private void validateSalesRepresentative(Integer salesRepNumber) {

        if (salesRepNumber == null) {
            return;
        }

        if (salesRepNumber <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sales representative number must be positive");
        }

        if (!employeeRepository.existsById(salesRepNumber)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sales representative does not exist with ID: "
                            + salesRepNumber);
        }
    }

    private void normalizeCustomer(Customer customer) {

        customer.setCustomerName(
                trimValue(customer.getCustomerName()));

        customer.setContactFirstName(
                trimValue(customer.getContactFirstName()));

        customer.setContactLastName(
                trimValue(customer.getContactLastName()));

        customer.setPhone(
                trimValue(customer.getPhone()));

        customer.setAddressLine1(
                trimValue(customer.getAddressLine1()));

        customer.setAddressLine2(
                trimOptionalValue(customer.getAddressLine2()));

        customer.setCity(
                trimValue(customer.getCity()));

        customer.setState(
                trimOptionalValue(customer.getState()));

        customer.setPostalCode(
                trimOptionalValue(customer.getPostalCode()));

        customer.setCountry(
                trimValue(customer.getCountry()));
    }

    private String trimValue(String value) {
        return value == null ? null : value.strip();
    }

    private String trimOptionalValue(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.strip();
    }

    private void validateRequiredField(
            String value, String fieldName, int maxLength) {

        if (value == null || value.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required");
        }

        validateOptionalField(value, fieldName, maxLength);
    }

    private void validateOptionalField(
            String value, String fieldName, int maxLength) {

        if (value == null) {
            return;
        }

        if (value.length() > maxLength) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " cannot exceed "
                            + maxLength + " characters");
        }

        if (value.codePoints()
                .anyMatch(Character::isISOControl)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " contains invalid characters");
        }
    }

    private void validateMeaningfulText(
            String value, String fieldName) {

        if (!value.codePoints()
                .anyMatch(Character::isLetterOrDigit)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must contain letters or numbers");
        }
    }

    private void validatePersonName(
            String value, String fieldName) {

        if (!value.matches("[\\p{L}\\p{M} .'\u2019\\-]+")
                || !value.codePoints()
                .anyMatch(Character::isLetter)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " contains invalid characters");
        }
    }

    private void validatePhone(String phone) {

        if (!phone.matches("\\+?[0-9(). -]+")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid phone number format");
        }

        String digits = phone.replaceAll("[^0-9]", "");

        if (digits.length() < 7 || digits.length() > 15) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Phone number must contain 7 to 15 digits");
        }
    }

    private void validateLocation(
            String value, String fieldName) {

        if (!value.matches("[\\p{L}\\p{M}\\p{N} .'\u2019(),\\-/]+")
                || !value.codePoints()
                .anyMatch(Character::isLetter)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " contains invalid characters");
        }
    }

    private void validatePostalCode(String postalCode) {

        if (!postalCode.matches("[\\p{L}0-9 -]+")
                || !postalCode.codePoints()
                .anyMatch(Character::isLetterOrDigit)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid postal code format");
        }
    }

    private void validateCreditLimit(BigDecimal creditLimit) {

        if (creditLimit == null) {
            return;
        }

        if (creditLimit.compareTo(BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Credit limit cannot be negative");
        }

        if (creditLimit.compareTo(
                new BigDecimal("99999999.99")) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Credit limit exceeds maximum allowed value");
        }

        if (creditLimit.stripTrailingZeros().scale() > 2) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Credit limit can have maximum two decimal places");
        }
    }

    private boolean hasMySqlErrorCode(
            Throwable exception, int errorCode) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof SQLException sqlException) {

                SQLException current = sqlException;

                while (current != null) {

                    if (current.getErrorCode() == errorCode) {
                        return true;
                    }

                    current = current.getNextException();
                }
            }

            cause = cause.getCause();
        }

        return false;
    }
}
