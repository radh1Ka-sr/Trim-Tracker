package com.example.backendsaloon.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "saloons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Saloon {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(nullable = false)
	private String password;

	@Column(nullable = false, name = "saloon_name")
	private String saloonName;

	@Column(nullable = false)
	private String address;

	private String imageAddress;

	/** Next free slot end (queue), same role as legacy Mongo endTime */
	private Instant scheduleEnd;

	@OneToMany(mappedBy = "saloon", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("sortOrder ASC")
	@Builder.Default
	private List<SaloonServiceLine> serviceLines = new ArrayList<>();

	@ManyToMany
	@JoinTable(
			name = "saloon_users",
			joinColumns = @JoinColumn(name = "saloon_id"),
			inverseJoinColumns = @JoinColumn(name = "user_id")
	)
	@Builder.Default
	private Set<User> linkedUsers = new HashSet<>();
}
