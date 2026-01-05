package ru.xevgenx.api.handler;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.xevgenx.domain.exception.ValidationException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> notFound(ValidationException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(body(HttpStatus.BAD_REQUEST, "Data invalid", ex.getMessage(), req));
    }

    private ErrorResponse body(HttpStatus s, String title, String detail, HttpServletRequest req) {
        return new ErrorResponse(title, s.value(), detail, req.getRequestURI());
    }
}
