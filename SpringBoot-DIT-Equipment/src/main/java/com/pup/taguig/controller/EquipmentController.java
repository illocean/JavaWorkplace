package com.pup.taguig.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pup.taguig.dto.EquipmentRequestDTO;
import com.pup.taguig.dto.EquipmentResponseDTO;
import com.pup.taguig.service.EquipmentService;

@RestController
@RequestMapping("/equipment")
public class EquipmentController {

	@Autowired
	private EquipmentService equipmentService;

	@GetMapping
	public List<EquipmentResponseDTO> getAllEquipment() {
		return equipmentService.getAllEquipment();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public EquipmentResponseDTO addEquipment(@RequestBody EquipmentRequestDTO request) {
		return equipmentService.addEquipment(request);
	}

	@GetMapping("/{id}")
	public EquipmentResponseDTO getEquipmentById(@PathVariable Long id) {
		return equipmentService.getEquipmentById(id);
	}

	@PutMapping("/{id}")
	public EquipmentResponseDTO updateEquipment(@PathVariable Long id,
			@RequestBody EquipmentRequestDTO request) {
		return equipmentService.updateEquipment(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteEquipment(@PathVariable Long id) {
		equipmentService.deleteEquipment(id);
	}

	@GetMapping("/status/{status}")
	public List<EquipmentResponseDTO> filterByStatus(@PathVariable String status) {
		return equipmentService.filterByStatus(status);
	}

	@GetMapping("/low-stock")
	public List<EquipmentResponseDTO> getLowStockEquipment(
			@RequestParam(defaultValue = "10") int threshold) {
		return equipmentService.getLowStockEquipment(threshold);
	}

}
