package com.example.employee_app.repository;

import com.example.employee_app.entity.FileUploadLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FileUploadLogRepository
        extends JpaRepository<FileUploadLog, Long>, JpaSpecificationExecutor<FileUploadLog> {
}
