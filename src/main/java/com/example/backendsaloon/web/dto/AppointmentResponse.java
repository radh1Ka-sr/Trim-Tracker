package com.example.backendsaloon.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

@Value
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AppointmentResponse {

	@JsonProperty("_id")
	String id;

	String userId;
	String saloonId;
	List<String> services;
	BigDecimal totalPrice;
	String startTime;
	String endTime;
	String saloonName;
	String saloonAddress;
	String userName;

	String deletedAt;
}
