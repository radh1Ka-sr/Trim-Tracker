package com.example.backendsaloon.web;

import com.example.backendsaloon.domain.Appointment;
import com.example.backendsaloon.domain.DeletedAppointment;
import com.example.backendsaloon.domain.Saloon;
import com.example.backendsaloon.domain.SaloonServiceLine;
import com.example.backendsaloon.domain.User;
import com.example.backendsaloon.web.dto.AppointmentResponse;
import com.example.backendsaloon.web.dto.SaloonResponse;
import com.example.backendsaloon.web.dto.UserResponse;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public final class ResponseMapper {

	private static final DateTimeFormatter ISO_INSTANT = DateTimeFormatter.ISO_INSTANT;

	private ResponseMapper() {
	}

	public static SaloonResponse toSaloonResponse(Saloon s) {
		List<String> services = new ArrayList<>();
		List<BigDecimal> prices = new ArrayList<>();
		List<Integer> times = new ArrayList<>();
		for (SaloonServiceLine line : s.getServiceLines()) {
			services.add(line.getServiceName());
			prices.add(line.getPrice());
			times.add(line.getAverageMinutes());
		}
		long end = s.getScheduleEnd() == null ? 0L : s.getScheduleEnd().toEpochMilli();
		return SaloonResponse.builder()
				.id(String.valueOf(s.getId()))
				.name(s.getName())
				.email(s.getEmail())
				.saloonName(s.getSaloonName())
				.address(s.getAddress())
				.imageAddress(s.getImageAddress())
				.services(services)
				.prices(prices)
				.averageTimes(times)
				.endTime(end)
				.build();
	}

	public static UserResponse toUserResponse(User u) {
		List<String> appointmentIds = new ArrayList<>();
		for (Appointment a : u.getAppointments()) {
			appointmentIds.add(String.valueOf(a.getId()));
		}
		return UserResponse.builder()
				.id(String.valueOf(u.getId()))
				.name(u.getName())
				.email(u.getEmail())
				.phone(u.getPhone())
				.gender(u.getGender())
				.appointments(appointmentIds)
				.services(new ArrayList<>(u.getRecentServices()))
				.build();
	}

	public static AppointmentResponse toAppointmentResponse(Appointment a) {
		return AppointmentResponse.builder()
				.id(String.valueOf(a.getId()))
				.userId(String.valueOf(a.getUser().getId()))
				.saloonId(String.valueOf(a.getSaloon().getId()))
				.services(new ArrayList<>(a.getServices()))
				.totalPrice(a.getTotalPrice())
				.startTime(formatInstant(a.getStartTime()))
				.endTime(formatInstant(a.getEndTime()))
				.saloonName(a.getSaloonName())
				.saloonAddress(a.getSaloonAddress())
				.userName(a.getUserName())
				.deletedAt(null)
				.build();
	}

	public static AppointmentResponse toDeletedAppointmentResponse(DeletedAppointment d) {
		return AppointmentResponse.builder()
				.id(String.valueOf(d.getId()))
				.userId(String.valueOf(d.getUserId()))
				.saloonId(String.valueOf(d.getSaloonId()))
				.services(new ArrayList<>(d.getServices()))
				.totalPrice(d.getTotalPrice())
				.startTime(formatInstant(d.getStartTime()))
				.endTime(formatInstant(d.getEndTime()))
				.saloonName(d.getSaloonName())
				.saloonAddress(d.getSaloonAddress())
				.userName(d.getUserName())
				.deletedAt(formatInstant(d.getDeletedAt()))
				.build();
	}

	/**
	 * ISO-8601 instant string; {@code new Date(...)} in the browser parses this reliably.
	 */
	public static String formatInstant(Instant instant) {
		if (instant == null) {
			return null;
		}
		return ISO_INSTANT.format(instant);
	}

	/**
	 * Legacy-style string closer to {@code Date#toString()} for booking responses.
	 */
	public static String formatInstantLegacy(Instant instant) {
		if (instant == null) {
			return null;
		}
		return Date.from(instant).toString();
	}
}
