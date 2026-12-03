package amitab.cupcake.controller;

import amitab.cupcake.dto.*;
import amitab.cupcake.exception.ApiException;
import amitab.cupcake.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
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

import javax.print.DocFlavor;
import java.time.Duration;
import java.util.Arrays;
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


    @GetMapping("/logout")
    private ResponseEntity<MessageResponseDto> logoutUser(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String refreshToken = getRefreshToken(request);
        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logoutUser(refreshToken);
        }
        clearCookies(response);
        return ResponseEntity.ok(new MessageResponseDto("User logged out successfully"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refreshAccessToken(
            HttpServletRequest request,
            HttpServletResponse response
    ){
        String refreshToken = getRefreshToken(request);
        if (refreshToken == null){
            throw new ApiException(401, "Unauthorized request, please login");
        }
        TokenPair tokens = authService.refreshAccessToken(refreshToken);
        setTokenCookies(response, tokens);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new LoginResponseDto(tokens.userId(), tokens.accessToken()));
    }

    private String getRefreshToken(
            HttpServletRequest request
    ) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie ck : cookies) {
            if (REFRESH_TOKEN_NAME.equals(ck.getName())) {
                return ck.getValue();
            }
        }
        return null;
    }

   private void clearCookies(HttpServletResponse response) {
        ResponseCookie accessCookie = setCookies(ACCESS_TOKEN_NAME, "", 0);
        ResponseCookie refreshCookie = setCookies(REFRESH_TOKEN_NAME, "", 0);
        response.setHeader("Set-Cookie", accessCookie.toString());
        response.setHeader("Set-Cookie", refreshCookie.toString());
   }


    private void setTokenCookies(HttpServletResponse response, TokenPair tokens) {
        ResponseCookie accessCookie = setCookies(ACCESS_TOKEN_NAME, tokens.accessToken(), accessTtl);
        ResponseCookie refreshCookie = setCookies(REFRESH_TOKEN_NAME, tokens.refreshToken(), refreshTtl);
        response.addHeader("Set-Cookie", accessCookie.toString());
        response.addHeader("Set-Cookie", refreshCookie.toString());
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
