package security;

import entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationSeconds;

    public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration-seconds:3600}") long exp) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationSeconds = exp;
    }

    public String generate(User u) {
        Date now = new Date();
        return Jwts.builder().subject(String.valueOf(u.getId())).claim("role", u.getRole().name())
                .issuedAt(now).expiration(new Date(now.getTime() + expirationSeconds * 1000)).signWith(key).compact();
    }
    public long getExpirationSeconds() { return expirationSeconds; }
}
