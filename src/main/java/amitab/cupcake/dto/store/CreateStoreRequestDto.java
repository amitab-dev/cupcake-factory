package amitab.cupcake.dto.store;

import jakarta.validation.constraints.NotBlank;

public record CreateStoreRequestDto(
        @NotBlank(message = "Store name is required")
        String name
) {
}
