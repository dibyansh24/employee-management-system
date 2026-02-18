package com.example.employee_app.service;

import com.example.employee_app.dto.EmployeeFilter;
import com.example.employee_app.entity.Employee;
import com.example.employee_app.repository.EmployeeRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }


    public List<Employee> getEmployees(EmployeeFilter filter) {
        String sortDir = filter.getSortDir() != null ? filter.getSortDir() : "asc";
        String sortBy = filter.getSortBy() != null ? filter.getSortBy() : "id";
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        int page = filter.getPage() != null ? filter.getPage() : 0;
        int size = filter.getSize() != null ? filter.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<Employee> spec = (root, query, cb) -> cb.conjunction();

        String empId = filter.getEmpId();
        if (empId != null && !empId.isBlank()) {
            spec = spec.and((root, q, cb2) ->
                    cb2.equal(root.get("empId"), empId));
        }

        String name = filter.getName();
        if (name != null && !name.isBlank()) {
            String pattern = "%" + name.toLowerCase() + "%";
            spec = spec.and((root, q, cb2) ->
                    cb2.like(cb2.lower(root.get("name")), pattern));
        }

        String departmentName = filter.getDepartmentName();
        if (departmentName != null && !departmentName.isBlank()) {
            String pattern = "%" + departmentName.toLowerCase() + "%";
            spec = spec.and((root, q, cb2) ->
                    cb2.like(cb2.lower(root.join("department").get("name")), pattern));
        }
        return employeeRepository.findAll(spec, pageable).getContent();
    }

    public void activateEmployee(String empId) {
        employeeRepository.findByEmpId(empId).ifPresent(employee -> {
            employee.setActivated(true);
            employeeRepository.save(employee);
        });
    }

    public void saveEmployeesFromBody(List<Employee> employees) {
        employeeRepository.saveAll(employees);
    }
}
