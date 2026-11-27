package com.pup.taguig.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pup.taguig.model.Equipment;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

	List<Equipment> findByStatus(String status);

	List<Equipment> findByQuantityLessThanEqual(int threshold);

}
