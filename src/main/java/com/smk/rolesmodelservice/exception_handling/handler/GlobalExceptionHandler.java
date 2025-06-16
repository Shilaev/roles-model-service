package com.smk.rolesmodelservice.exception_handling.handler;

import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.exception_handling.exception.SecurityException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.reactive.result.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    public ResponseEntity<String> handleDBException(DBException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).contentType(MediaType.APPLICATION_JSON)
                .body("Data Base Exception: " + exception.getMessage() + exception.getCause());
    }

    public ResponseEntity<String> handleSecurityException(SecurityException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).contentType(MediaType.APPLICATION_JSON)
                .body("Security Exception: " + exception.getMessage() + exception.getCause());
    }

}
