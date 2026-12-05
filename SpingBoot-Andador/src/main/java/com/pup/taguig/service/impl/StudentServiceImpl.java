package com.pup.taguig.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pup.taguig.dto.StudentRequestDTO;
import com.pup.taguig.dto.StudentResponseDTO;
import com.pup.taguig.model.Student;
import com.pup.taguig.repository.StudentMapper;
import com.pup.taguig.service.StudentService;

@Service
public class StudentServiceImpl implements StudentService {

	@Autowired
	StudentMapper studentMapper;
	
	@Override
	public List<StudentResponseDTO> retrieveAllStudents() {

		List<Student> students = new ArrayList<Student>();
		List<StudentResponseDTO> dto = new ArrayList<StudentResponseDTO>();
		
		students = studentMapper.retrieveAllStudents();
		
		for (Student student : students) {
			
			StudentResponseDTO response = new StudentResponseDTO();
			
			response.setFirstName(student.getFirstName());
			response.setMiddleName(student.getMiddleName());
			response.setLastName(student.getLastName());
			response.setStudentNum(student.getStudentNum());
			response.setAge(calculateAge(student.getBirthDate()));
			dto.add(response);
		}
		return dto;
	}

	@Override
	public Long addStudent(StudentRequestDTO request) {
		//transfer, so we do this: 'since we sholdnt let in the exact object
		//request is only to implementation, so it needs to transfer to go to mapper model
		Student student = new Student();
		
		student.setFirstName(request.getFirstName());
		student.setLastName(request.getLastName());
		student.setMiddleName(request.getMiddleName());
		student.setBirthDate(request.getBirthDate());
		
		student.setStudentNum(generateStudentNumber());
		
		studentMapper.addStudent(student);
		return student.getStudentNum();
	}
	
	//generate 
	private Long generateStudentNumber() {
		DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
		
		String dtStr = LocalDateTime.now().format(format);
		long id = Long.parseLong(dtStr);
		
		return id;
	}
	
	private int calculateAge(LocalDate birthDate) {
		return Period.between(birthDate, LocalDate.now()).getYears();
	}

	@Override
	public Long deleteStudentByStudentNum(Long studentNum) {
		return studentMapper.deleteStudentByStudentNum(studentNum) == null ? 0L : 1L;
	}

	@Override
	public Long updateStudent(Long studentNum, StudentRequestDTO request) {
		Student student = new Student();
		
		student.setFirstName(request.getFirstName());
		student.setLastName(request.getLastName());
		student.setMiddleName(request.getMiddleName());
		student.setBirthDate(request.getBirthDate());
		
		student.setStudentNum(studentNum);
		
		return studentMapper.updateStudent(student);
	}

}
