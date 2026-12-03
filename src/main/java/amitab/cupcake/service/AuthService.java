package amitab.cupcake.service;

import amitab.cupcake.dto.*;
import amitab.cupcake.exception.ApiException;
import amitab.cupcake.model.User;
import amitab.cupcake.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public RegisterResponseDto registerUser(
            @Valid RegisterRequestDto body
    ) {
        String email = User.normalizeEmail(body.email());
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "User with this email exists");
        }

        User user = new User();
        user.setFullName(body.fullName());
        user.setEmail(User.normalizeEmail(body.email()));
        user.setPassword(passwordEncoder.encode(body.password()));

        User createdUser = userRepository.save(user);
        return RegisterResponseDto.from(createdUser);
    }

    public TokenPair loginUser(
            @Valid LoginRequestDto body
    ) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(body.email(), body.password())
        );

        User user = (User) authentication.getPrincipal();
        return tokenService.issueRootToken(user);
    }

    public void logoutUser(String refreshToken) {
        tokenService.revokeRefreshToken(refreshToken);
    }

    public TokenPair refreshAccessToken(String refreshToken) {
        return tokenService.rotateAccessToken(refreshToken);
    }
}
