package com.example.backendsaloon.service;

import com.example.backendsaloon.domain.Appointment;
import com.example.backendsaloon.domain.Saloon;
import com.example.backendsaloon.domain.SaloonServiceLine;
import com.example.backendsaloon.domain.User;
import com.example.backendsaloon.repository.AppointmentRepository;
import com.example.backendsaloon.repository.SaloonRepository;
import com.example.backendsaloon.repository.UserRepository;
import com.example.backendsaloon.web.ResponseMapper;
import com.example.backendsaloon.web.SecurityUtils;
import com.example.backendsaloon.web.dto.AppointmentResponse;
import com.example.backendsaloon.web.dto.BookAppointmentRequest;
import com.example.backendsaloon.web.dto.SaloonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserAppointmentService {

	private final UserRepository userRepository;
	private final SaloonRepository saloonRepository;
	private final AppointmentRepository appointmentRepository;

	@Transactional(readOnly = true)
	public List<SaloonResponse> listSaloons() {
		SecurityUtils.requireEndUser();
		return saloonRepository.findAll().stream()
				.map(ResponseMapper::toSaloonResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public SaloonResponse getSaloon(Long saloonId) {
		SecurityUtils.requireEndUser();
		Saloon saloon = saloonRepository.findById(saloonId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saloon not found"));
		return ResponseMapper.toSaloonResponse(saloon);
	}

	@Transactional(readOnly = true)
	public List<AppointmentResponse> myAppointments() {
		var principal = SecurityUtils.requireEndUser();
		User user = userRepository.findByEmail(principal.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		return appointmentRepository.findByUser_IdOrderByStartTimeAsc(user.getId()).stream()
				.map(ResponseMapper::toAppointmentResponse)
				.toList();
	}

	@Transactional
	public Map<String, Object> bookAppointment(Long saloonId, BookAppointmentRequest request) {
		var principal = SecurityUtils.requireEndUser();
		User user = userRepository.findByEmail(principal.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		Saloon saloon = saloonRepository.findById(saloonId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saloon not found"));

		Map<String, SaloonServiceLine> menu = saloon.getServiceLines().stream()
				.collect(Collectors.toMap(SaloonServiceLine::getServiceName, line -> line, (a, b) -> a));

		BigDecimal totalPrice = BigDecimal.ZERO;
		int totalMinutes = 0;
		for (String serviceName : request.getServices()) {
			SaloonServiceLine line = menu.get(serviceName);
			if (line == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown service: " + serviceName);
			}
			totalPrice = totalPrice.add(line.getPrice());
			totalMinutes += line.getAverageMinutes();
		}

		Instant now = Instant.now();
		Instant currentEnd = saloon.getScheduleEnd();
		Instant startTime;
		if (currentEnd == null || now.isAfter(currentEnd)) {
			startTime = now;
		} else {
			startTime = currentEnd;
		}
		Instant endTime = startTime.plus(totalMinutes, ChronoUnit.MINUTES);
		saloon.setScheduleEnd(endTime);

		Appointment appointment = Appointment.builder()
				.user(user)
				.saloon(saloon)
				.services(List.copyOf(request.getServices()))
				.totalPrice(totalPrice)
				.startTime(startTime)
				.endTime(endTime)
				.saloonName(saloon.getSaloonName())
				.saloonAddress(saloon.getAddress())
				.userName(user.getName())
                .createdAt(Instant.now())
                .status("scheduled")
				.build();

		user.getRecentServices().clear();
		user.getRecentServices().addAll(request.getServices());
		saloon.getLinkedUsers().add(user);

		appointmentRepository.save(appointment);
		saloonRepository.save(saloon);
		userRepository.save(user);

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("message", "Appointment booked successfully");
		body.put("totalPrice", totalPrice);
		body.put("startTime", ResponseMapper.formatInstantLegacy(startTime));
		body.put("endTime", ResponseMapper.formatInstantLegacy(endTime));
		body.put("appointmentId", String.valueOf(appointment.getId()));
		return body;
	}
}
