package com.example.backendsaloon.web;

import com.example.backendsaloon.service.SaloonAccountService;
import com.example.backendsaloon.service.SaloonCatalogService;
import com.example.backendsaloon.service.SaloonDashboardService;
import com.example.backendsaloon.web.dto.AddSaloonServiceRequest;
import com.example.backendsaloon.web.dto.SaloonLoginRequest;
import com.example.backendsaloon.web.dto.SaloonSignupRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/saloon")
@RequiredArgsConstructor
public class SaloonController {

	private final SaloonAccountService saloonAccountService;
	private final SaloonDashboardService saloonDashboardService;
	private final SaloonCatalogService saloonCatalogService;

	@PostMapping("/signup")
	public ResponseEntity<Map<String, Object>> signup(@Valid @RequestBody SaloonSignupRequest request) {
		return ResponseEntity.ok(saloonAccountService.signup(request));
	}

	@PostMapping("/login")
	public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody SaloonLoginRequest request) {
		return ResponseEntity.ok(saloonAccountService.login(request));
	}

	@PostMapping("/services")
	public ResponseEntity<Map<String, Object>> addService(@Valid @RequestBody AddSaloonServiceRequest request) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("message", "Service added successfully");
		body.put("saloon", saloonCatalogService.addService(SecurityUtils.requireSaloonOwner(), request));
		return ResponseEntity.ok(body);
	}

	@GetMapping({ "", "/" })
	public ResponseEntity<Map<String, Object>> home() {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("message", "Success");
		body.put("data", saloonDashboardService.listAppointments());
		return ResponseEntity.ok(body);
	}

	@DeleteMapping("/{appointmentId}")
	public ResponseEntity<Map<String, String>> deleteAppointment(@PathVariable Long appointmentId) {
		saloonDashboardService.deleteAppointment(appointmentId);
		return ResponseEntity.ok(Map.of("message", "Appointment deleted successfully"));
	}

	@GetMapping("/deleted-appointments")
	public ResponseEntity<Map<String, Object>> deletedAppointments() {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("message", "Success");
		body.put("data", saloonDashboardService.listDeletedAppointments());
		return ResponseEntity.ok(body);
	}
}
