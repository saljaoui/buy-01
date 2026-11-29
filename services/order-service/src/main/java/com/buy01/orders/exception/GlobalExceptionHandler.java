package com.buy01.orders.exception;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import com.buy01.orders.model.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import com.buy01.events.exception.OutOfStockException;
import com.buy01.events.order.CheckoutResponse;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ProductExistsInCartException.class)
    public ResponseEntity<ErrorResponse> handleInvalidFile(ProductExistsInCartException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "Product_Exists_In_Cart", ex.getMessage(), request);
    }

    @ExceptionHandler (ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFound(ProductNotFoundException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "Product_Not_Found", ex.getMessage(), request);
    }

    @ExceptionHandler (CartNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCartNotFound(CartNotFoundException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "Cart_Not_Found", ex.getMessage(), request);
    }

    @ExceptionHandler (EmptyCartException.class)
    public ResponseEntity<ErrorResponse> handleCartNotFound(EmptyCartException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Empty_Cart", ex.getMessage(), request);
    }

    @ExceptionHandler(OutOfStockException.class)
    public ResponseEntity<List<CheckoutResponse>> handleOutOfStock(OutOfStockException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getItems());
    }

    @ExceptionHandler (MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
            .map(e -> e.getField() + ": " + e.getDefaultMessage())
            .collect(Collectors.joining(", "));
        return buildResponse(HttpStatus.BAD_REQUEST, "Validation_Error", message, request);
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String errorCode, String message, HttpServletRequest request) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .error(errorCode)
                .message(message)
                .path(request.getRequestURI())
                .build();
        return new ResponseEntity<>(errorResponse, status);
    }
}
