package com.pup.taguig.service;

import java.util.List;

import com.pup.taguig.dto.StudentRequestDTO;
import com.pup.taguig.dto.StudentResponseDTO;

public interface StudentService {

	public List<StudentResponseDTO> retrieveAllStudents();
	
	public Long addStudent(StudentRequestDTO request);
}
