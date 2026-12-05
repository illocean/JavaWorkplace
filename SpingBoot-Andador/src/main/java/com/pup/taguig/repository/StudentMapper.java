package com.pup.taguig.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.pup.taguig.model.Student;

@Mapper
public interface StudentMapper {

	public Long addStudent(Student student);
	
	public List<Student> retrieveAllStudents();
	
	public Long deleteStudentByStudentNum(Long studentNum);
	
	public Long updateStudent(Student student);
}
