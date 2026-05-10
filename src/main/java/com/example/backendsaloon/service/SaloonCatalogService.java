package com.example.backendsaloon.service;

import com.example.backendsaloon.domain.Saloon;
import com.example.backendsaloon.domain.SaloonServiceLine;
import com.example.backendsaloon.repository.SaloonRepository;
import com.example.backendsaloon.security.JwtPrincipal;
import com.example.backendsaloon.web.ResponseMapper;
import com.example.backendsaloon.web.dto.AddSaloonServiceRequest;
import com.example.backendsaloon.web.dto.SaloonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class SaloonCatalogService {

	private final SaloonRepository saloonRepository;

	@Transactional
	public SaloonResponse addService(JwtPrincipal principal, AddSaloonServiceRequest request) {
		Saloon saloon = saloonRepository.findByEmail(principal.getEmail())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saloon not found"));

		String name = request.getServiceName().trim();
		boolean duplicate = saloon.getServiceLines().stream()
				.anyMatch(line -> line.getServiceName().equalsIgnoreCase(name));
		if (duplicate) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A service with this name already exists");
		}

		int nextOrder = saloon.getServiceLines().stream()
				.mapToInt(SaloonServiceLine::getSortOrder)
				.max()
				.orElse(-1) + 1;

		SaloonServiceLine line = SaloonServiceLine.builder()
				.saloon(saloon)
				.serviceName(name)
				.price(request.getPrice())
				.averageMinutes(request.getAverageMinutes())
				.sortOrder(nextOrder)
				.build();
		saloon.getServiceLines().add(line);
		saloonRepository.save(saloon);
		return ResponseMapper.toSaloonResponse(saloon);
	}
}
