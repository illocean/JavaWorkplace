package com.pup.taguig.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pup.taguig.dto.EmployeeRequestDTO;
import com.pup.taguig.dto.EmployeeResponseDTO;
import com.pup.taguig.model.Employee;
import com.pup.taguig.repository.EmployeeRepository;
import com.pup.taguig.service.EmployeeService;

@Service
public class EmployeeServiceImpl implements EmployeeService{
	
	private static final Logger LOGGER = LogManager.getLogger(EmployeeServiceImpl.class);
	
	private final EmployeeRepository repository;
	
	private List<EmployeeResponseDTO> employees = 
							//"new" creates object
							new ArrayList<EmployeeResponseDTO>();

	EmployeeServiceImpl(EmployeeRepository repository) {
		this.repository = repository;
	}
	
	public List<EmployeeResponseDTO> getAllEmployees() {
		return employees;
	}

	@Override
	public EmployeeResponseDTO addEmployee(EmployeeRequestDTO request) {
		
		EmployeeResponseDTO response = convertRequestToResponse(request);
		//employees.add(response);
		
		
		Employee employee = new Employee(request.getName(),
										request.getPosition(),
										request.getSalary());
		repository.save(employee);
		return response;
	}
	
	private EmployeeResponseDTO convertRequestToResponse(EmployeeRequestDTO request) {
		
		EmployeeResponseDTO response = new EmployeeResponseDTO();
		
		response.setId(request.getId());
		response.setName(request.getName());
		response.setPosition(request.getPosition());
		response.setSalary(request.getSalary());
		
		return response;
	}
	

	@Override
	public EmployeeResponseDTO getEmployeeById(Long id) {
		LOGGER.debug("----- start ----");
		
		//it retrieves data from database   
		//                          select * from employees where id = ?
		Employee employee = repository.findById(id).orElseThrow(()->
													new RuntimeException("Employee not Found " + id)); 
		
		//converts object 'employee' to EmployeeResponseDTO'
		EmployeeResponseDTO response = convertEmployeeToResponse(employee);
		
		LOGGER.debug("----- end ----");
		return response;
	}
	
	private EmployeeResponseDTO convertEmployeeToResponse(Employee employee) {

		EmployeeResponseDTO responseDTO = new EmployeeResponseDTO();
		System.out.println(employee.toString());
		
		responseDTO.setId(employee.getId());
		responseDTO.setName(employee.getName());
		responseDTO.setPosition(employee.getPosition());
		responseDTO.setSalary(employee.getSalary());
		
		return responseDTO;
	}

	@Override
	public List<EmployeeResponseDTO> employeeFilter(EmployeeRequestDTO request) {
		List<EmployeeResponseDTO> response = new ArrayList<EmployeeResponseDTO>();
		
		List<Employee> employees = null;
		
							//customized findByName
		employees = repository.findByName(request.getName());
		
		//business logic:
		for (Employee employee : employees) {
			response.add(convertEmployeeToResponse(employee));
		}
		
		return response;
	}
}
