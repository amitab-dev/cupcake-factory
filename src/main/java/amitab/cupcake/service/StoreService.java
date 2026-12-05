package amitab.cupcake.service;

import amitab.cupcake.dto.store.CreateStoreRequestDto;
import amitab.cupcake.dto.store.StoreResponseDto;
import amitab.cupcake.exception.ApiException;
import amitab.cupcake.model.Store;
import amitab.cupcake.model.User;
import amitab.cupcake.repository.StoreRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;

    public StoreResponseDto createStore(@Valid CreateStoreRequestDto body, User owner) {
        String slug = generateSlug(body.name());
        if (storeRepository.existsBySlug(slug)) {
            throw new ApiException(400, "Store with the slug exists, Please try again");
        }
        Store store = Store.builder()
                .owner(owner)
                .name(body.name())
                .slug(slug)
                .build();
        Store createdStore = storeRepository.save(store);
        return StoreResponseDto.from(createdStore);
    }

    private String generateSlug(String storeName) {
        List<Character> charArr = new ArrayList<>();
        for (int i = 0; i < storeName.length(); i++) {
            char ch = storeName.charAt(i);
            if (!Character.isLetterOrDigit(ch)) {
                continue;
            }
            charArr.add(ch);
        }
        String baseName = charArr.toString();
        return baseName + System.currentTimeMillis();
    }
}
