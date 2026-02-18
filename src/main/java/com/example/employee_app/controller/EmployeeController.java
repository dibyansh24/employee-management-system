package com.example.employee_app.controller;
import com.example.employee_app.dto.EmployeeFilter;
import com.example.employee_app.entity.Employee;
import com.example.employee_app.service.EmployeeService;
import com.example.employee_app.service.EmployeeUploadService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeUploadService employeeUploadService;
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeUploadService employeeUploadService,
                              EmployeeService employeeService) {
        this.employeeUploadService = employeeUploadService;
        this.employeeService = employeeService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadEmployees(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty");
        }
        String result = employeeUploadService.uploadEmployeesFromExcel(file);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<List<Employee>> getEmployees(EmployeeFilter filter) {
        List<Employee> result = employeeService.getEmployees(filter);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/activate")
    public ResponseEntity<String> activateEmployee(@RequestParam String empId) {
        employeeService.activateEmployee(empId);
        return ResponseEntity.ok("Employee activated (if empId was valid).");
    }

    @PostMapping
    public ResponseEntity<Void> addEmployeesFromBody(@RequestBody List<Employee> employees) {
        employeeService.saveEmployeesFromBody(employees);
        return ResponseEntity.ok().build();
    }
}
