package com.pup.taguig.repository;

import org.apache.ibatis.annotations.Mapper;

import com.pup.taguig.model.Student;

@Mapper
public interface StudentMapper {

	public Long addStudent(Student student);
}
