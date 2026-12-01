package amitab.cupcake.controller;

import amitab.cupcake.dto.*;
import amitab.cupcake.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.micrometer.observation.autoconfigure.ObservationProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    private static final String ACCESS_TOKEN_NAME = "cupcake_access_token";
    private static final String REFRESH_TOKEN_NAME = "cupcake_refresh_token";

    @Value("${jwt.ttl-in-sec}")
    private long accessTtl;

    @Value("${refresh-ttl-in-sec}")
    private long refreshTtl;

    @PostMapping("/")
    public ResponseEntity<RegisterResponseDto> registerUser(
            @Valid @RequestBody RegisterRequestDto body
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerUser(body));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(
            @Valid @RequestBody LoginRequestDto body,
            HttpServletResponse response
    ) {
        TokenPair tokens = authService.loginUser(body);
        setTokenCookies(response, tokens);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new LoginResponseDto(
                        tokens.userId(),
                        tokens.accessToken()
                ));
    }


    private void setTokenCookies(HttpServletResponse response, TokenPair tokens) {
        ResponseCookie accessCookie = setCookies(ACCESS_TOKEN_NAME, tokens.accessToken(), accessTtl);
        ResponseCookie refreshCookie = setCookies(REFRESH_TOKEN_NAME, tokens.refreshToken(), refreshTtl);
        response.setHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
        response.setHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }

    private ResponseCookie setCookies(String name, String value, long maxAgeInSec) {
        return ResponseCookie
                .from(name, value)
                .secure(true)
                .httpOnly(true)
                .path("/")
                .sameSite("lax")
                .maxAge(Duration.ofSeconds(maxAgeInSec))
                .build();
    }
}
