package com.smk.rolesmodelservice.exception_handling.handler;

import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.exception_handling.exception.SecurityException;
import org.springdoc.api.ErrorMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.reactive.result.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    public ResponseEntity<ErrorMessage> handleDBException(DBException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).contentType(MediaType.APPLICATION_JSON)
                .body(new ErrorMessage("Data Base Exception: " + exception.getMessage() + exception.getCause()));
    }

    public ResponseEntity<ErrorMessage> handleSecurityException(SecurityException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).contentType(MediaType.APPLICATION_JSON)
                .body(new ErrorMessage("Security Exception: " + exception.getMessage() + exception.getCause()));
    }

}
