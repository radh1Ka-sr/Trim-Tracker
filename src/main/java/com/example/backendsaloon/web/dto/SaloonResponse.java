package com.example.backendsaloon.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

@Value
@Builder
public class SaloonResponse {

	@JsonProperty("_id")
	String id;

	String name;
	String email;
	String saloonName;
	String address;
	String imageAddress;
	List<String> services;
	List<BigDecimal> prices;
	List<Integer> averageTimes;

	/** Epoch millis for client-side numeric sort (legacy {@code endTime}). */
	long endTime;
}
