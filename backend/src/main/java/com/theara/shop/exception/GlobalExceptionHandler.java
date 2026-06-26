package com.theara.shop.exception;

import com.theara.shop.constant.ErrorCode;
import com.theara.shop.dto.response.NormalizeResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<NormalizeResponse<Void>> handleStatus(ResponseStatusException ex) {
        ErrorCode code = switch (ex.getStatusCode().value()) {
            case 404 -> ErrorCode.NOT_FOUND;
            case 409 -> ErrorCode.CONFLICT;
            case 400 -> ErrorCode.BAD_REQUEST;
            default -> ErrorCode.INTERNAL_SERVER_ERROR;
        };
        return build(code, ex.getReason());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<NormalizeResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return build(ErrorCode.BAD_REQUEST, message);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<NormalizeResponse<Void>> handleGeneric(Exception ex) {
        log.error("Unhandled exception", ex);
        return build(ErrorCode.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    private ResponseEntity<NormalizeResponse<Void>> build(ErrorCode code, String message) {
        NormalizeResponse<Void> response = new NormalizeResponse<>(null);
        response.setResultCode(code.getCode());
        response.setResult(code.isResult());
        response.setResultMessage(message != null ? message : code.getDescription());
        return ResponseEntity.status(code.getHttpStatus()).body(response);
    }
}
