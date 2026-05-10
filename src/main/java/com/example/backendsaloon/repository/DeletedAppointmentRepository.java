package com.example.backendsaloon.repository;

import com.example.backendsaloon.domain.DeletedAppointment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeletedAppointmentRepository extends JpaRepository<DeletedAppointment, Long> {

	@EntityGraph(attributePaths = {"services"})
	List<DeletedAppointment> findBySaloonIdOrderByDeletedAtDesc(Long saloonId);
}
