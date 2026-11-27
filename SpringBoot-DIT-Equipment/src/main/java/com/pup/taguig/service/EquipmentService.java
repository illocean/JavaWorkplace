package com.pup.taguig.service;

import java.util.List;

import com.pup.taguig.dto.EquipmentRequestDTO;
import com.pup.taguig.dto.EquipmentResponseDTO;

public interface EquipmentService {

	List<EquipmentResponseDTO> getAllEquipment();

	EquipmentResponseDTO addEquipment(EquipmentRequestDTO request);

	EquipmentResponseDTO getEquipmentById(Long id);

	EquipmentResponseDTO updateEquipment(Long id, EquipmentRequestDTO request);

	void deleteEquipment(Long id);

	List<EquipmentResponseDTO> filterByStatus(String status);

	List<EquipmentResponseDTO> getLowStockEquipment(int threshold);

}
