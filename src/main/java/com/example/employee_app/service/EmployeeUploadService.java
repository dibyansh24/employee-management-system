package com.example.employee_app.service;
import com.example.employee_app.entity.Department;
import com.example.employee_app.entity.Employee;
import com.example.employee_app.entity.FileUploadLog;
import com.example.employee_app.repository.DepartmentRepository;
import com.example.employee_app.repository.EmployeeRepository;
import com.example.employee_app.repository.FileUploadLogRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeUploadService {


    private static final List<String> ALLOWED_DEPARTMENTS = Arrays.asList(
            "IT", "HR", "Finance", "Marketing", "Operations", "Sales", "Engineering"
    );

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final FileUploadLogRepository fileUploadLogRepository;
    private final MailService mailService;

    public EmployeeUploadService(DepartmentRepository departmentRepository,
                                 EmployeeRepository employeeRepository,
                                 FileUploadLogRepository fileUploadLogRepository,
                                 MailService mailService) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.fileUploadLogRepository = fileUploadLogRepository;
        this.mailService = mailService;
    }

    public String uploadEmployeesFromExcel(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        FileUploadLog log = new FileUploadLog();
        log.setFileName(fileName);
        log.setCreatedAt(LocalDateTime.now());
        List<String> errors = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            if (rowIterator.hasNext()) {
                rowIterator.next();
            }

            int createdCount = 0;
            int totalRows = 0;
            int skippedEmptyRows = 0;

            while (rowIterator.hasNext()) {
                totalRows++;
                Row row = rowIterator.next();

                String name = getCellStringSafe(row.getCell(0));
                String empId = getCellStringSafe(row.getCell(1));
                Double salary = getCellNumeric(row.getCell(2));
                String deptName = getCellStringSafe(row.getCell(3));
                String email = getCellStringSafe(row.getCell(4));


                if (isRowCompletelyEmpty(name, empId, deptName, email)) {
                    skippedEmptyRows++;
                    continue;
                }
                if (name.isEmpty() || empId.isEmpty() || email.isEmpty() || deptName.isEmpty()) {
                    errors.add("Row " + totalRows + ": Missing required fields");
                    continue;
                }
                if (!ALLOWED_DEPARTMENTS.contains(deptName)) {
                    errors.add("Row " + totalRows + ": Invalid department '" + deptName +
                            "'. Allowed: " + String.join(", ", ALLOWED_DEPARTMENTS));
                    continue;
                }
                if (employeeRepository.findByEmpId(empId).isPresent()) {
                    errors.add("Row " + totalRows + ": Employee ID '" + empId + "' already exists");
                } else if (employeeRepository.findByEmail(email).isPresent()) {
                    errors.add("Row " + totalRows + ": Email '" + email + "' already exists");
                } else {

                    Department department = findOrCreateDepartment(deptName);
                    Employee employee = new Employee();
                    employee.setName(name);
                    employee.setEmpId(empId);
                    employee.setSalary(salary);
                    employee.setEmail(email);
                    employee.setDepartment(department);
                    employee.setActivated(false);

                    employeeRepository.save(employee);
                    createdCount++;

                    try {
                        mailService.sendOnboardingMail(employee);
                    } catch (Exception e) {
                        errors.add("Row " + totalRows + ": Email failed for " + empId);
                    }
                }
            }

            log.setStatus(createdCount > 0 ? "SUCCESS" : "FAIL");
            String logMessage = String.format("Created %d employees from %d rows. Skipped %d empty rows.",
                    createdCount, totalRows, skippedEmptyRows);

            if (!errors.isEmpty()) {
                logMessage += ". " + errors.size() + " validation errors.";
                String errorMsg = String.join("; ", errors);
                log.setErrorMessage(errorMsg.length() > 900 ? errorMsg.substring(0, 900) + "..." : errorMsg);
            } else {
                log.setErrorMessage(null);
            }

            log.setStatus("SUCCESS");
            fileUploadLogRepository.save(log);

            return logMessage;

        } catch (Exception ex) {
            log.setStatus("FAIL");
            log.setErrorMessage("File processing failed: " + ex.getMessage());
            fileUploadLogRepository.save(log);
            return "File processing failed: " + ex.getMessage();
        }
    }
    private String getCellStringSafe(Cell cell) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.STRING) {
            String value = cell.getStringCellValue();
            return value != null ? value.trim() : "";
        }
        return "";
    }

    private Double getCellNumeric(Cell cell) {
        if (cell == null || cell.getCellType() != CellType.NUMERIC) {
            return null;
        }
        return cell.getNumericCellValue();
    }
    private boolean isRowCompletelyEmpty(String name, String empId, String deptName, String email) {
        return name.isEmpty() && empId.isEmpty() && deptName.isEmpty() && email.isEmpty();
    }

    private Department findOrCreateDepartment(String name) {
        Optional<Department> optional = departmentRepository.findByNameIgnoreCase(name);
        if (optional.isPresent()) {
            return optional.get();
        }
        Department department = new Department(name);
        return departmentRepository.save(department);
    }
}
