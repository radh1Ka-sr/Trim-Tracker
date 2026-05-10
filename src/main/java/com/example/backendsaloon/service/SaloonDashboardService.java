package com.example.backendsaloon.service;

import com.example.backendsaloon.domain.Appointment;
import com.example.backendsaloon.domain.DeletedAppointment;
import com.example.backendsaloon.domain.Saloon;
import com.example.backendsaloon.repository.AppointmentRepository;
import com.example.backendsaloon.repository.DeletedAppointmentRepository;
import com.example.backendsaloon.repository.SaloonRepository;
import com.example.backendsaloon.web.ResponseMapper;
import com.example.backendsaloon.web.SecurityUtils;
import com.example.backendsaloon.web.dto.AppointmentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaloonDashboardService {

	private final SaloonRepository saloonRepository;
	private final AppointmentRepository appointmentRepository;
	private final DeletedAppointmentRepository deletedAppointmentRepository;

	@Transactional(readOnly = true)
	public List<AppointmentResponse> listAppointments() {
		var principal = SecurityUtils.requireSaloonOwner();
		Saloon saloon = saloonRepository.findByEmail(principal.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saloon not found"));
		return appointmentRepository.findBySaloon_IdOrderByStartTimeAsc(saloon.getId()).stream()
				.map(ResponseMapper::toAppointmentResponse)
				.toList();
	}

	@Transactional
	public void deleteAppointment(Long appointmentId) {
		var principal = SecurityUtils.requireSaloonOwner();
		Saloon saloon = saloonRepository.findByEmail(principal.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saloon not found"));

		Appointment appointment = appointmentRepository.findById(appointmentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

		if (!appointment.getSaloon().getId().equals(saloon.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Appointment does not belong to this saloon");
		}

		DeletedAppointment archived = DeletedAppointment.builder()
				.userId(appointment.getUser().getId())
				.saloonId(appointment.getSaloon().getId())
				.services(new ArrayList<>(appointment.getServices()))
				.totalPrice(appointment.getTotalPrice())
				.startTime(appointment.getStartTime())
				.endTime(appointment.getEndTime())
				.saloonName(appointment.getSaloonName())
				.saloonAddress(appointment.getSaloonAddress())
				.userName(appointment.getUserName())
				.deletedAt(Instant.now())
				.build();
		deletedAppointmentRepository.save(archived);
		appointmentRepository.delete(appointment);
	}

	@Transactional(readOnly = true)
	public List<AppointmentResponse> listDeletedAppointments() {
		var principal = SecurityUtils.requireSaloonOwner();
		Saloon saloon = saloonRepository.findByEmail(principal.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saloon not found"));
		return deletedAppointmentRepository.findBySaloonIdOrderByDeletedAtDesc(saloon.getId()).stream()
				.map(ResponseMapper::toDeletedAppointmentResponse)
				.toList();
	}
}
