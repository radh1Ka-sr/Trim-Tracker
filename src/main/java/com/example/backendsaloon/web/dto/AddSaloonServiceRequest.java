package com.example.backendsaloon.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AddSaloonServiceRequest {

	@NotBlank
	private String serviceName;

	@NotNull
	@DecimalMin("0.01")
	private BigDecimal price;

	@NotNull
	@Min(1)
	@Max(1440)
	private Integer averageMinutes;
}
