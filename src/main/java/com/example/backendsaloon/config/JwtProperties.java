package com.example.backendsaloon.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

	/**
	 * Symmetric key material; hashed to 256 bits for HS256.
	 */
	private String secret = "pratik";

	private long expirationMs = 3_600_000L;
}
