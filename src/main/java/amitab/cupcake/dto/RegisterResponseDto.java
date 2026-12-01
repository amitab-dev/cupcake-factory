package amitab.cupcake.dto;

import amitab.cupcake.model.UserRoles;
import amitab.cupcake.model.User;

import java.time.Instant;
import java.util.UUID;

public record RegisterResponseDto(
        UUID id,
        String fullName,
        String email,
        String avatar,
        UserRoles role,
        Instant createdAt,
        Instant updatedAt
) {
    public static RegisterResponseDto from(User user) {
        return new RegisterResponseDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getAvatar(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
