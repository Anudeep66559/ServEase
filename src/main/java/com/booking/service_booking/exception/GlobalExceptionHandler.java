package com.booking.service_booking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleResourceNotFound(
                        ResourceNotFoundException exception) {

                ErrorResponse error = new ErrorResponse(
                                exception.getMessage(),
                                404);

                return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidationErrors(
                        MethodArgumentNotValidException exception) {

                String errorMessage = exception.getBindingResult()
                                .getFieldErrors()
                                .get(0)
                                .getDefaultMessage();

                ErrorResponse error = new ErrorResponse(
                                errorMessage,
                                400);

                return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ErrorResponse> handleIllegalArgument(
                        IllegalArgumentException exception) {

                ErrorResponse error = new ErrorResponse(
                                exception.getMessage(),
                                409);

                return new ResponseEntity<>(error, HttpStatus.CONFLICT);
        }
}