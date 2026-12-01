package amitab.cupcake.dto;

import org.springframework.http.HttpStatus;

import java.time.Instant;

public record ErrorResponseDto(
        boolean success,
        String message,
        String path,
        Instant timestamp
) {
}
