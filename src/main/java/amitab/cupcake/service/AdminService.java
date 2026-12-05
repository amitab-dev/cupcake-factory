package amitab.cupcake.service;

import amitab.cupcake.dto.RegisterResponseDto;
import amitab.cupcake.dto.admin.CreateAdminRequestDto;
import amitab.cupcake.exception.ApiException;
import amitab.cupcake.model.User;
import amitab.cupcake.model.UserRoles;
import amitab.cupcake.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${server.secret-pin}")
    private String secretPin;

    public RegisterResponseDto registerAdmin(@Valid CreateAdminRequestDto body) {
        if (userRepository.existsByEmail(body.email())) {
            throw new ApiException(400, "User with the email exists");
        }

        if (!body.secretPin().equals(secretPin)) {
            throw new ApiException(403, "Invalid credentials");
        }

        User createdAdmin = userRepository.save(
                User.builder()
                        .fullName(body.fullName())
                        .email(User.normalizeEmail(body.email()))
                        .password(passwordEncoder.encode(body.password()))
                        .role(UserRoles.ADMIN)
                        .build()
        );
        return RegisterResponseDto.from(createdAdmin);
    }
}
