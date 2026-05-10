package com.example.backendsaloon.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SaloonLoginRequest {

	@NotBlank
	@Email
	private String email;

	@NotBlank
	private String password;
}
