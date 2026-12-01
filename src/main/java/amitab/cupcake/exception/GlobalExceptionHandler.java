package amitab.cupcake.exception;

import amitab.cupcake.dto.ErrorResponseDto;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponseDto> handleApiException(ApiException ex,HttpServletRequest request) {
        return build(ex, request);
    }

    private ResponseEntity<ErrorResponseDto> build(ApiException ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.getStatus()).body(
                new ErrorResponseDto(
                        false,
                        ex.getMessage(),
                        request.getRequestURI(),
                        Instant.now()
                )
        );
    }
}
