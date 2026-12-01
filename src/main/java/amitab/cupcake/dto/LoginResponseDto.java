package amitab.cupcake.dto;

import java.util.UUID;

public record LoginResponseDto(
        UUID userId,
        String accessToken
) {
}
