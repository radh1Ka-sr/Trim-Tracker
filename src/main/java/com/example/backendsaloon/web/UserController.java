package com.example.backendsaloon.web;

import com.example.backendsaloon.service.UserAccountService;
import com.example.backendsaloon.service.UserAppointmentService;
import com.example.backendsaloon.web.dto.BookAppointmentRequest;
import com.example.backendsaloon.web.dto.UserLoginRequest;
import com.example.backendsaloon.web.dto.UserSignupRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

	private final UserAccountService userAccountService;
	private final UserAppointmentService userAppointmentService;

	@PostMapping("/signup")
	public ResponseEntity<Map<String, Object>> signup(@Valid @RequestBody UserSignupRequest request) {
		return ResponseEntity.ok(userAccountService.signup(request));
	}

	@PostMapping("/login")
	public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody UserLoginRequest request) {
		return ResponseEntity.ok(userAccountService.login(request));
	}

	@GetMapping("/myAppointments")
	public ResponseEntity<Map<String, Object>> myAppointments() {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("myAppointments", userAppointmentService.myAppointments());
		return ResponseEntity.ok(body);
	}

	@GetMapping({ "", "/" })
	public ResponseEntity<Map<String, Object>> listSaloons() {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("saloon", userAppointmentService.listSaloons());
		return ResponseEntity.ok(body);
	}

	@GetMapping("/{saloonId}")
	public ResponseEntity<Map<String, Object>> getSaloon(@PathVariable Long saloonId) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("data", userAppointmentService.getSaloon(saloonId));
		return ResponseEntity.ok(body);
	}

	@PostMapping("/{saloonId}/appointment")
	public ResponseEntity<Map<String, Object>> book(
			@PathVariable Long saloonId,
			@Valid @RequestBody BookAppointmentRequest request
	) {
		return ResponseEntity.ok(userAppointmentService.bookAppointment(saloonId, request));
	}
}
