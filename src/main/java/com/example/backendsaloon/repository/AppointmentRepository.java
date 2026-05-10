package com.example.backendsaloon.repository;

import com.example.backendsaloon.domain.Appointment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	@EntityGraph(attributePaths = {"services", "user", "saloon"})
	List<Appointment> findBySaloon_IdOrderByStartTimeAsc(Long saloonId);

	@EntityGraph(attributePaths = {"services", "user", "saloon"})
	List<Appointment> findByUser_IdOrderByStartTimeAsc(Long userId);
}
