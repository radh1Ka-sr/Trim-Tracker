package com.example.backendsaloon.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class SaloonSignupRequest {

	@NotBlank
	private String name;

	@NotBlank
	@Email
	private String email;

	@NotBlank
	private String password;

	@NotBlank
	private String saloonName;

	@NotBlank
	private String address;

	private String imageAddress;

	@NotEmpty
	private List<String> services;

	@NotEmpty
	private List<Number> prices;

	@NotEmpty
	private List<Number> averageTimes;
}
