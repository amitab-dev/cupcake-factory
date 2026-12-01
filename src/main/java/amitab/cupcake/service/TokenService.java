package amitab.cupcake.service;

import amitab.cupcake.dto.TokenPair;
import amitab.cupcake.exception.ApiException;
import amitab.cupcake.model.Tokens;
import amitab.cupcake.model.User;
import amitab.cupcake.model.UserType;
import amitab.cupcake.repository.TokenRepository;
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

    @Value("${refresh-ttl-in-sec}")
    private long refreshTtl;

    public TokenPair issueRootToken(User user) {
        String accessToken = jwtService.issueAccessToken(user);
        if (accessToken == null) {
            throw new ApiException(500, "Accesstoken gen failed");
        }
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
}
