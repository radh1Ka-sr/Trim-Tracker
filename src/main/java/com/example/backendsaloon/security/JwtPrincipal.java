package com.example.backendsaloon.security;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@EqualsAndHashCode
@RequiredArgsConstructor
public final class JwtPrincipal {

	private final JwtRole role;
	private final String email;
}
