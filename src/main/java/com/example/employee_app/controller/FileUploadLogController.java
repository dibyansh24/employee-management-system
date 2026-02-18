package com.example.employee_app.controller;

import com.example.employee_app.entity.FileUploadLog;
import com.example.employee_app.service.FileUploadLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/logs")
public class FileUploadLogController {

    private final FileUploadLogService fileUploadLogService;

    public FileUploadLogController(FileUploadLogService fileUploadLogService) {
        this.fileUploadLogService = fileUploadLogService;
    }

    @GetMapping
    public ResponseEntity<Page<FileUploadLog>> getLogs(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        Page<FileUploadLog> result = fileUploadLogService.getLogs(pageable);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
