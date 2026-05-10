package com.example.backendsaloon.security;

import com.example.backendsaloon.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JwtService {

	private final JwtProperties jwtProperties;

	public String createUserSignupToken(String email) {
		return buildToken(Map.of("email", email, "role", "user"), email);
	}

	public String createSaloonSignupToken(String email) {
		return buildToken(Map.of("email", email, "role", "saloon"), email);
	}

	public String createUserLoginToken(String email) {
		return buildToken(Map.of("user", email), email);
	}

	public String createSaloonLoginToken(String email) {
		return buildToken(Map.of("saloon", email), email);
	}

	public Optional<JwtPrincipal> parse(String token) {
		try {
			Claims claims = Jwts.parser()
					.verifyWith(signingKey())
					.build()
					.parseSignedClaims(token)
					.getPayload();
			if (claims.get("user", String.class) != null) {
				return Optional.of(new JwtPrincipal(JwtRole.END_USER, claims.get("user", String.class)));
			}
			if (claims.get("saloon", String.class) != null) {
				return Optional.of(new JwtPrincipal(JwtRole.SALOON_OWNER, claims.get("saloon", String.class)));
			}
			return Optional.empty();
		} catch (Exception ex) {
			return Optional.empty();
		}
	}

	private String buildToken(Map<String, Object> claims, String subject) {
		Date now = new Date();
		Date exp = new Date(now.getTime() + jwtProperties.getExpirationMs());
		return Jwts.builder()
				.claims(claims)
				.subject(subject)
				.issuedAt(now)
				.expiration(exp)
				.signWith(signingKey())
				.compact();
	}

	private SecretKey signingKey() {
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256")
					.digest(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
			return Keys.hmacShaKeyFor(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
