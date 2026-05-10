package com.example.backendsaloon.service;

import com.example.backendsaloon.domain.User;
import com.example.backendsaloon.repository.UserRepository;
import com.example.backendsaloon.security.JwtService;
import com.example.backendsaloon.web.ResponseMapper;
import com.example.backendsaloon.web.dto.UserLoginRequest;
import com.example.backendsaloon.web.dto.UserSignupRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserAccountService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	@Transactional
	public Map<String, Object> signup(UserSignupRequest req) {
		if (userRepository.existsByEmail(req.getEmail())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User already exists");
		}
		User user = User.builder()
				.name(req.getName())
				.email(req.getEmail())
				.password(passwordEncoder.encode(req.getPassword()))
				.phone(req.getPhone())
				.gender(req.getGender())
				.build();
		userRepository.save(user);
		String token = jwtService.createUserSignupToken(user.getEmail());
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("message", "User created successfully");
		body.put("token", token);
		return body;
	}

	@Transactional(readOnly = true)
	public Map<String, Object> login(UserLoginRequest req) {
		User user = userRepository.findByEmail(req.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid email or password"));
		if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid email or password");
		}
		String token = jwtService.createUserLoginToken(user.getEmail());
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("message", "Logged in successfully");
		body.put("token", token);
		body.put("user", ResponseMapper.toUserResponse(user));
		return body;
	}
}
