package com.example.backendsaloon.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class UserResponse {

	@JsonProperty("_id")
	String id;

	String name;
	String email;
	String phone;
	String gender;
	List<String> appointments;
	List<String> services;
}
