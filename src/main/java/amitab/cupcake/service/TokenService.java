package amitab.cupcake.service;

import amitab.cupcake.dto.TokenPair;
import amitab.cupcake.exception.ApiException;
import amitab.cupcake.model.Tokens;
import amitab.cupcake.model.User;
import amitab.cupcake.model.UserType;
import amitab.cupcake.repository.TokenRepository;
import amitab.cupcake.repository.UserRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@RequiredArgsConstructor
@Service
public class TokenService {

    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final TokenRepository tokenRepository;
    private final UserRepository userRepository;

    @Value("${refresh-ttl-in-sec}")
    private long refreshTtl;

    public TokenPair issueRootToken(User user) {
        String accessToken = jwtService.issueAccessToken(user);
        String refreshToken = refreshTokenService.issueRefreshToken();
        String hashedRefreshToken = refreshTokenService.hashRefreshToken(refreshToken);

        Instant now = Instant.now();
        Tokens token = new Tokens();
        token.setUser(user);
        token.setUserType(UserType.ROOT);
        token.setRefreshToken(hashedRefreshToken);
        token.setExpiresAt(now.plusSeconds(refreshTtl));

        tokenRepository.save(token);

        return new TokenPair(
                user.getId(),
                accessToken,
                refreshToken
        );
    }

    @Transactional
    public void revokeRefreshToken(String refreshToken) {
        Instant now = Instant.now();
        String hashedRefreshToken = refreshTokenService.hashRefreshToken(refreshToken);
        tokenRepository.findByRefreshToken(hashedRefreshToken)
                .filter((token) -> token.getRevokedAt() == null)
                .ifPresent((token) -> token.setExpiresAt(now));
    }

    @Transactional
    public TokenPair rotateAccessToken(String refreshToken) {
        Instant now = Instant.now();
        String hashedRefreshToken = refreshTokenService.hashRefreshToken(refreshToken);
        Tokens token = tokenRepository.findByRefreshToken(hashedRefreshToken)
                .orElseThrow(() -> new ApiException(401, "Invalid Refresh token"));
        if (token.getExpiresAt() != null) {
            throw new ApiException(400, "Toke reuse detected, logging all out");
        }
        token.setExpiresAt(now);
        User user = userRepository.findById(token.getUser().getId())
                .orElseThrow(() -> new ApiException(404, "User not found"));
        return issueRootToken(user);
    }
}
