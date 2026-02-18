package com.example.employee_app.service;

import com.example.employee_app.entity.FileUploadLog;
import com.example.employee_app.repository.FileUploadLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class FileUploadLogService {

    private final FileUploadLogRepository fileUploadLogRepository;

    public FileUploadLogService(FileUploadLogRepository fileUploadLogRepository) {
        this.fileUploadLogRepository = fileUploadLogRepository;
    }

    public Page<FileUploadLog> getLogs(Pageable pageable) {
        return fileUploadLogRepository.findAll(pageable);
    }
}
