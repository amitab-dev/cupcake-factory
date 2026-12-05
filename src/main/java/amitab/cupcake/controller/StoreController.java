package amitab.cupcake.controller;

import amitab.cupcake.dto.store.CreateStoreRequestDto;
import amitab.cupcake.dto.store.StoreResponseDto;
import amitab.cupcake.model.User;
import amitab.cupcake.service.StoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @PostMapping("/")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<StoreResponseDto> createUser(
            @RequestBody @Valid CreateStoreRequestDto body,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(storeService.createStore(body, user));
    }
}
