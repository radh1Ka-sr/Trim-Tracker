package com.example.backendsaloon.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "deleted_appointments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeletedAppointment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long userId;

	@Column(nullable = false)
	private Long saloonId;

	@Column(precision = 12, scale = 2)
	private BigDecimal totalPrice;

	private Instant startTime;

	private Instant endTime;

	private String saloonName;

	private String saloonAddress;

	private String userName;

	@ElementCollection
	@CollectionTable(name = "deleted_appointment_services", joinColumns = @JoinColumn(name = "deleted_appointment_id"))
	@OrderColumn(name = "sort_order")
	@Column(name = "service_name")
	@Builder.Default
	private List<String> services = new ArrayList<>();

	@Column(nullable = false)
	private Instant deletedAt;
}
