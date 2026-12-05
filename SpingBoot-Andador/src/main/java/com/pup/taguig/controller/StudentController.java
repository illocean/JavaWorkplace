package com.pup.taguig.controller;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pup.taguig.dto.StudentRequestDTO;
import com.pup.taguig.dto.StudentResponseDTO;
import com.pup.taguig.service.StudentService;

//1st step

@RestController
@RequestMapping("student")
public class StudentController {
	
	@Autowired
	private StudentService service;
	
	@GetMapping
	public List<StudentResponseDTO> getAllStudents() {
		return service.retrieveAllStudents();
	}
	
	@PostMapping()
	public Long addStudent(@RequestBody StudentRequestDTO student) {
		Long result = null;
		
		if (Objects.nonNull(student)) {
			result = service.addStudent(student);
		}
		return result;
	}
	
	@DeleteMapping("/{studentNum}")
	public void deleteStudent(@PathVariable Long studentNum) {
		service.deleteStudentByStudentNum(studentNum);
	}
	
	@PutMapping("/{studentNum}")
	public Long updateStudent(@PathVariable Long studentNum, @RequestBody StudentRequestDTO student) {
		return service.updateStudent(studentNum, student);
	}
}
