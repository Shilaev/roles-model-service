package com.smk.rolesmodelservice.exception_handling.handler;

import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.exception_handling.exception.SecurityException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.reactive.result.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    public ResponseEntity<String> handleDBException(DBException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).contentType(MediaType.APPLICATION_JSON)
                .body("Ошибка базы данных: " + exception.getMessage() + exception.getCause());
    }

    public ResponseEntity<String> handleDBException(DuplicateKeyException exception) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).contentType(MediaType.APPLICATION_JSON)
                .body("Ошибка базы данных: " + exception.getMessage() + exception.getCause());
    }

    public ResponseEntity<String> handleSecurityException(SecurityException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).contentType(MediaType.APPLICATION_JSON)
                .body("Ошибка безопасности" + exception.getMessage() + exception.getCause());
    }


}
