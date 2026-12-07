package com.cbm.classic_business_model_BE.employee.repository;

import com.cbm.classic_business_model_BE.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository
        extends JpaRepository<Employee, Integer> {
}