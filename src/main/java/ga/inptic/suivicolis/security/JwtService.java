package ga.inptic.suivicolis.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Creation et verification des jetons JWT (signature HMAC-SHA256). */
@Service
public class JwtService {

    private final SecretKey cle;
    private final long dureeMinutes;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.duree-minutes}") long dureeMinutes) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.dureeMinutes = dureeMinutes;
    }

    public long getDureeMinutes() {
        return dureeMinutes;
    }

    public String generer(String username, String role) {
        Date maintenant = new Date();
        Date expiration = new Date(maintenant.getTime() + dureeMinutes * 60_000L);
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(maintenant)
                .expiration(expiration)
                .signWith(cle)
                .compact();
    }

    /** Retourne le nom d'utilisateur si le jeton est valide et non expire, sinon un Optional vide. */
    public Optional<String> extraireUsername(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(cle).build().parseSignedClaims(token).getPayload();
            return Optional.ofNullable(claims.getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
