package com.cbm.classic_business_model_BE.employee.repository;

import java.util.Optional;
import com.cbm.classic_business_model_BE.employee.entity.Employee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository
        extends JpaRepository<Employee, Integer> {

    @Override
    @EntityGraph(attributePaths = {"office", "manager"})
    Page<Employee> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"office", "manager"})
    Page<Employee>
    findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrJobTitleContainingIgnoreCaseOrOffice_CityContainingIgnoreCaseOrOffice_CountryContainingIgnoreCaseOrManager_FirstNameContainingIgnoreCaseOrManager_LastNameContainingIgnoreCase(
            String firstName,
            String lastName,
            String email,
            String jobTitle,
            String city,
            String country,
            String managerFirstName,
            String managerLastName,
            Pageable pageable
    );

//    These methods check duplicate emails during Add and Edit operations

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndEmployeeNumberNot(
            String email,
            Integer employeeNumber
    );

    Optional<Employee> findFirstByOrderByEmployeeNumberDesc();
}