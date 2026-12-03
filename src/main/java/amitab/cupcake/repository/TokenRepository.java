package amitab.cupcake.repository;

import amitab.cupcake.model.Tokens;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TokenRepository extends JpaRepository<Tokens, UUID> {
    Optional<Tokens> findByRefreshToken(String refreshToken);
}
