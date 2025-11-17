package com.luv2code.springboot.todos.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ExceptionHandlers {


    @ExceptionHandler(value = RuntimeException.class)
    public ResponseEntity<ExceptionResponse> handleAllExceptions(RuntimeException exc) {
        return buildResponseEntity(exc, HttpStatus.INTERNAL_SERVER_ERROR);
    }



    private ResponseEntity<ExceptionResponse> buildResponseEntity(Exception exc, HttpStatus status) {
        ExceptionResponse error = new ExceptionResponse();
        error.setMessage(exc.getMessage());
        error.setStatus(status.value());
        error.setTimestamp(System.currentTimeMillis());
        return new ResponseEntity<>(error, status);
    }
}