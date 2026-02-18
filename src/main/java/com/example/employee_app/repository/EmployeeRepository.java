package com.example.employee_app.repository;

import com.example.employee_app.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {
    Optional<Employee> findByEmpId(String empId);
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByNameIgnoreCase(String name);
}
