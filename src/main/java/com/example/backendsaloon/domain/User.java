package com.example.backendsaloon.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false)
	private String password;

	private String phone;

	private String gender;

	@OneToMany(mappedBy = "user")
	private List<Appointment> appointments = new ArrayList<>();

	@ElementCollection
	@CollectionTable(name = "user_services", joinColumns = @JoinColumn(name = "user_id"))
	@OrderColumn(name = "sort_order")
	@Column(name = "service_name")
	@Builder.Default
	private List<String> recentServices = new ArrayList<>();
}
