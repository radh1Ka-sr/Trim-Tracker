package com.example.backendsaloon.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id")
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "saloon_id")
	private Saloon saloon;

	@Column(precision = 12, scale = 2)
	private BigDecimal totalPrice;

	private Instant startTime;

	private Instant endTime;

	private String saloonName;

	private String saloonAddress;

	private String userName;

    private Instant createdAt;

    private String status; // e.g., "scheduled", "completed"

	@ElementCollection
	@CollectionTable(name = "appointment_services", joinColumns = @JoinColumn(name = "appointment_id"))
	@OrderColumn(name = "sort_order")
	@Column(name = "service_name")
	@Builder.Default
	private List<String> services = new ArrayList<>();
}
