package com.pup.taguig.model;

import java.time.LocalDate;
import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Student {

	private Long id;
	private Long studentNum;
	private String firstName;
	private String lastName;
	private String middleName;
	private LocalDate birthDate;
}
