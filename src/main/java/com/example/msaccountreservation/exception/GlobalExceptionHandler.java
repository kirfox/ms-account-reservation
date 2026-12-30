package com.example.msaccountreservation.exception;

import lombok.extern.slf4j.Slf4j;
import org.openapitools.model.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ClientAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleClientAlreadyExists(
            ClientAlreadyExistsException e){
        log.warn("handleClientAlreadyExists: {}", e.getMessage());

        ErrorResponse errorResponse = new ErrorResponse()
                .errorCode(ErrorResponse.ErrorCodeEnum.CLIENT_ALREADY_EXISTS)
                .errorDescription(e.getMessage())
                .statusCode(409);

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException e) {
        log.warn("handleValidationException: {}", e.getMessage());
        String description = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        ErrorResponse errorResponse = new ErrorResponse()
                .errorCode(ErrorResponse.ErrorCodeEnum.VALIDATION_ERROR)
                .errorDescription(description)
                .statusCode(400);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleClientNotFound(ClientNotFoundException e) {
        log.warn("handleClientNotFound: {}", e.getMessage());
        ErrorResponse errorResponse = new ErrorResponse()
                .errorCode(ErrorResponse.ErrorCodeEnum.CLIENT_NOT_FOUND)
                .errorDescription(e.getMessage())
                .statusCode(404);

        return  ResponseEntity
                 .status(HttpStatus.NOT_FOUND)
                 .body(errorResponse);
    }

    @ExceptionHandler(ClientHasActiveAccountsException.class)
    public ResponseEntity<ErrorResponse> handleClientHasActiveAccounts(ClientHasActiveAccountsException e) {
        log.warn("handleClientHasActiveAccounts: {}", e.getMessage());
        ErrorResponse errorResponse = new ErrorResponse()
                .errorCode(ErrorResponse.ErrorCodeEnum.CLIENT_HAS_ACTIVE_ACCOUNTS)
                .errorDescription(e.getMessage())
                .statusCode(409);

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(errorResponse);
    }
}
