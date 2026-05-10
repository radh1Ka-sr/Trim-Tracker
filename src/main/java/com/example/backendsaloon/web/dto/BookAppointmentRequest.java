package com.example.backendsaloon.web.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BookAppointmentRequest {

	@NotEmpty
	private List<String> services;
}
