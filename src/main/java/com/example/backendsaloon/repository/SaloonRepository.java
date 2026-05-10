package com.example.backendsaloon.repository;

import com.example.backendsaloon.domain.Saloon;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SaloonRepository extends JpaRepository<Saloon, Long> {

	@EntityGraph(attributePaths = {"serviceLines"})
	Optional<Saloon> findByEmail(String email);

	boolean existsByEmail(String email);

	@EntityGraph(attributePaths = {"serviceLines"})
	@Override
	List<Saloon> findAll();

	@EntityGraph(attributePaths = {"serviceLines"})
	@Override
	Optional<Saloon> findById(Long id);
}
