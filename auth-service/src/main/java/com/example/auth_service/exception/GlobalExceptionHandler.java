package com.example.auth_service.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleConflict(DataIntegrityViolationException ex) {
        Map<String, String> response = new HashMap<>();

        String errorMessage = "Dữ liệu đã tồn tại trong hệ thống.";
        if (ex.getMessage() != null && ex.getMessage().contains("auth.email")) {
            errorMessage = "Email này đã được đăng ký. Vui lòng dùng email khác!";
        } else if (ex.getMessage() != null && ex.getMessage().contains("phone_number")) {
            errorMessage = "Số điện thoại này đã tồn tại!";
        }

        response.put("message", errorMessage);
        response.put("status", "400");

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Có lỗi hệ thống xảy ra: " + ex.getMessage());
        response.put("status", "500");
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}