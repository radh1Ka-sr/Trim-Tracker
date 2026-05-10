package com.example.backendsaloon.web;

import com.example.backendsaloon.security.JwtPrincipal;
import com.example.backendsaloon.security.JwtRole;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

public final class SecurityUtils {

	private SecurityUtils() {
	}

	public static Optional<JwtPrincipal> currentPrincipal() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !(auth.getPrincipal() instanceof JwtPrincipal)) {
			return Optional.empty();
		}
		return Optional.of((JwtPrincipal) auth.getPrincipal());
	}

	public static JwtPrincipal requireEndUser() {
		JwtPrincipal p = currentPrincipal().orElseThrow(() ->
				new ResponseStatusException(HttpStatus.FORBIDDEN, "Token is not valid please login"));
		if (p.getRole() != JwtRole.END_USER) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Token is not valid please login");
		}
		return p;
	}

	public static JwtPrincipal requireSaloonOwner() {
		JwtPrincipal p = currentPrincipal().orElseThrow(() ->
				new ResponseStatusException(HttpStatus.FORBIDDEN, "Token is not valid please login"));
		if (p.getRole() != JwtRole.SALOON_OWNER) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Token is not valid please login");
		}
		return p;
	}
}
