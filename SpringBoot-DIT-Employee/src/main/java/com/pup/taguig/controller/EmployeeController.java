package com.pup.taguig.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pup.taguig.dto.EmployeeRequestDTO;
import com.pup.taguig.dto.EmployeeResponseDTO;
import com.pup.taguig.service.EmployeeService;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

	@Autowired
	private EmployeeService employeeService;

	@GetMapping
	public List<EmployeeResponseDTO> getAllEmployees(){
		//calls the interface
		return employeeService.getAllEmployees();
	}

	@PostMapping
	public EmployeeResponseDTO addEmployee(@RequestBody EmployeeRequestDTO request) {

		return employeeService.addEmployee(request);
	}


	@GetMapping("/{id}")
	public EmployeeResponseDTO getEmployeeById(@PathVariable Long id) {

		return employeeService.getEmployeeById(id);
	}

	@PostMapping("/filter")
	public List<EmployeeResponseDTO> employeeFilter(@RequestBody(required = false) EmployeeRequestDTO request) {

		List<EmployeeResponseDTO> response = new ArrayList<>();

		if (Objects.nonNull(request) && Objects.nonNull(request.getName())) {
			response = employeeService.employeeFilter(request);
		}

		return response;
	}
}
