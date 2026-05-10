package com.example.backendsaloon.service;

import com.example.backendsaloon.domain.Saloon;
import com.example.backendsaloon.domain.SaloonServiceLine;
import com.example.backendsaloon.repository.SaloonRepository;
import com.example.backendsaloon.security.JwtService;
import com.example.backendsaloon.web.ResponseMapper;
import com.example.backendsaloon.web.dto.SaloonLoginRequest;
import com.example.backendsaloon.web.dto.SaloonSignupRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SaloonAccountService {

	private final SaloonRepository saloonRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	@Transactional
	public Map<String, Object> signup(SaloonSignupRequest req) {
		if (req.getServices().size() != req.getPrices().size() || req.getServices().size() != req.getAverageTimes().size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "services, prices, and averageTimes must match");
		}
		if (saloonRepository.existsByEmail(req.getEmail())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Saloon already exists");
		}
		Saloon saloon = Saloon.builder()
				.name(req.getName())
				.email(req.getEmail())
				.password(passwordEncoder.encode(req.getPassword()))
				.saloonName(req.getSaloonName())
				.address(req.getAddress())
				.imageAddress(req.getImageAddress() != null ? req.getImageAddress() : "")
				.build();
		for (int i = 0; i < req.getServices().size(); i++) {
			SaloonServiceLine line = SaloonServiceLine.builder()
					.saloon(saloon)
					.serviceName(req.getServices().get(i))
					.price(new BigDecimal(req.getPrices().get(i).toString()))
					.averageMinutes(req.getAverageTimes().get(i).intValue())
					.sortOrder(i)
					.build();
			saloon.getServiceLines().add(line);
		}
		saloonRepository.save(saloon);
		String token = jwtService.createSaloonSignupToken(saloon.getEmail());
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("message", "Saloon created successfully");
		body.put("token", token);
		return body;
	}

	@Transactional(readOnly = true)
	public Map<String, Object> login(SaloonLoginRequest req) {
		Saloon saloon = saloonRepository.findByEmail(req.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid email or password"));
		if (!passwordEncoder.matches(req.getPassword(), saloon.getPassword())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid email or password");
		}
		String token = jwtService.createSaloonLoginToken(saloon.getEmail());
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("message", "Logged in successfully");
		body.put("token", token);
		body.put("saloon", ResponseMapper.toSaloonResponse(saloon));
		return body;
	}
}
