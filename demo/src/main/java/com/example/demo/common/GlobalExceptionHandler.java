package com.example.demo.common;

import com.example.demo.menu.service.RoleNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ApiResult<Void>> handleRoleNotFound(RoleNotFoundException ex) {
        return ApiResult.error(ErrorCode.ROLE_NOT_FOUND, ex.getMessage());
    }
}
