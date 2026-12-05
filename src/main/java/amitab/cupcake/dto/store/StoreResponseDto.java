package amitab.cupcake.dto.store;

import amitab.cupcake.model.Store;
import amitab.cupcake.model.User;

import java.time.Instant;
import java.util.UUID;

public record StoreResponseDto(
        UUID id,
        User owner,
        String name,
        String slug,
        String avatar,
        Instant createdAt,
        Instant updatedAt
) {
    public static StoreResponseDto from(Store store) {
        return new StoreResponseDto(
                store.getId(),
                store.getOwner(),
                store.getName(),
                store.getSlug(),
                store.getAvatar(),
                store.getCreatedAt(),
                store.getUpdatedAt()
        );
    }
}
