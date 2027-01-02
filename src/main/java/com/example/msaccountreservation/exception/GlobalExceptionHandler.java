package com.example.msaccountreservation.exception;

import com.example.currency.exception.CurrencyServiceException;
import com.example.msaccountreservation.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ClientAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleClientAlreadyExists(
            ClientAlreadyExistsException e){
        log.warn("handleClientAlreadyExists: {}", e.getMessage());

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrorCode("CLIENT_ALREADY_EXISTS");
        errorResponse.setErrorDescription(e.getMessage());
        errorResponse.setStatusCode(409);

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

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrorCode("VALIDATION_ERROR");
        errorResponse.setErrorDescription(description);
        errorResponse.setStatusCode(400);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleClientNotFound(ClientNotFoundException e) {
        log.warn("handleClientNotFound: {}", e.getMessage());

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrorCode("CLIENT_NOT_FOUND");
        errorResponse.setErrorDescription(e.getMessage());
        errorResponse.setStatusCode(404);

        return  ResponseEntity
                 .status(HttpStatus.NOT_FOUND)
                 .body(errorResponse);
    }

    @ExceptionHandler(ClientHasActiveAccountsException.class)
    public ResponseEntity<ErrorResponse> handleClientHasActiveAccounts(ClientHasActiveAccountsException e) {
        log.warn("handleClientHasActiveAccounts: {}", e.getMessage());

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrorCode("CLIENT_HAS_ACTIVE_ACCOUNTS");
        errorResponse.setErrorDescription(e.getMessage());
        errorResponse.setStatusCode(409);

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(errorResponse);
    }

    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity<ErrorResponse> handleTimeout(TimeoutException e) {
        log.warn("handleTimeout: {}", e.getMessage());

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrorCode("REQUEST_TIMEOUT");
        errorResponse.setErrorDescription(e.getMessage());
        errorResponse.setStatusCode(504);

        return ResponseEntity
                .status(HttpStatus.GATEWAY_TIMEOUT)
                .body(errorResponse);
    }

    @ExceptionHandler(CurrencyServiceException.class)
    public ResponseEntity<ErrorResponse> handleCurrencyService(CurrencyServiceException e) {
        log.warn("handleCurrencyService: {}", e.getMessage());

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrorCode("EXTERNAL_SERVICE_ERROR");
        errorResponse.setErrorDescription(e.getMessage());
        errorResponse.setStatusCode(502);

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(errorResponse);
    }

    @ExceptionHandler(CompletionException.class)
    public ResponseEntity<ErrorResponse> handleCompletionException(CompletionException e) {

        ErrorResponse errorResponse = new ErrorResponse();

        if (e.getCause() instanceof  TimeoutException) {
            errorResponse.setErrorCode("REQUEST_TIMEOUT");
            errorResponse.setErrorDescription(e.getMessage());
            errorResponse.setStatusCode(504);
        } else if (e.getCause() instanceof  CurrencyServiceException) {
            errorResponse.setErrorCode("EXTERNAL_SERVICE_ERROR");
            errorResponse.setErrorDescription(e.getMessage());
            errorResponse.setStatusCode(502);
        } else {
            errorResponse.setErrorCode("INTERNAL_SERVER_ERROR");
            errorResponse.setErrorDescription(e.getMessage());
            errorResponse.setStatusCode(500);
        }

        return ResponseEntity
                .status(HttpStatus.valueOf(errorResponse.getStatusCode()))
                .body(errorResponse);
    }
}
