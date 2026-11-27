package com.pup.taguig.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.pup.taguig.dto.EquipmentRequestDTO;
import com.pup.taguig.dto.EquipmentResponseDTO;
import com.pup.taguig.model.Equipment;
import com.pup.taguig.repository.EquipmentRepository;
import com.pup.taguig.service.EquipmentService;

@Service
public class EquipmentServiceImpl implements EquipmentService {

	private final EquipmentRepository repository;

	EquipmentServiceImpl(EquipmentRepository repository) {
		this.repository = repository;
	}

	@Override
	public List<EquipmentResponseDTO> getAllEquipment() {
		return repository.findAll().stream()
				.map(this::convertEquipmentToResponse)
				.collect(Collectors.toList());
	}

	@Override
	public EquipmentResponseDTO addEquipment(EquipmentRequestDTO request) {

		Equipment equipment = new Equipment(request.getName(), request.getCategory(), request.getBrand(),
				request.getQuantity(), request.getStatus(), request.getLocation());
		repository.save(equipment);

		// the saved entity carries the generated id
		return convertEquipmentToResponse(equipment);
	}

	@Override
	public EquipmentResponseDTO getEquipmentById(Long id) {

		Equipment equipment = repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment not found: " + id));

		return convertEquipmentToResponse(equipment);
	}

	@Override
	public EquipmentResponseDTO updateEquipment(Long id, EquipmentRequestDTO request) {

		Equipment equipment = repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment not found: " + id));

		equipment.setName(request.getName());
		equipment.setCategory(request.getCategory());
		equipment.setBrand(request.getBrand());
		equipment.setQuantity(request.getQuantity());
		equipment.setStatus(request.getStatus());
		equipment.setLocation(request.getLocation());
		repository.save(equipment);

		return convertEquipmentToResponse(equipment);
	}

	@Override
	public void deleteEquipment(Long id) {

		Equipment equipment = repository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment not found: " + id));

		repository.delete(equipment);
	}

	@Override
	public List<EquipmentResponseDTO> filterByStatus(String status) {
		return repository.findByStatus(status).stream()
				.map(this::convertEquipmentToResponse)
				.collect(Collectors.toList());
	}

	@Override
	public List<EquipmentResponseDTO> getLowStockEquipment(int threshold) {
		return repository.findByQuantityLessThanEqual(threshold).stream()
				.map(this::convertEquipmentToResponse)
				.collect(Collectors.toList());
	}

	private EquipmentResponseDTO convertEquipmentToResponse(Equipment equipment) {

		EquipmentResponseDTO responseDTO = new EquipmentResponseDTO();

		responseDTO.setId(equipment.getId());
		responseDTO.setName(equipment.getName());
		responseDTO.setCategory(equipment.getCategory());
		responseDTO.setBrand(equipment.getBrand());
		responseDTO.setQuantity(equipment.getQuantity());
		responseDTO.setStatus(equipment.getStatus());
		responseDTO.setLocation(equipment.getLocation());

		return responseDTO;
	}

}
