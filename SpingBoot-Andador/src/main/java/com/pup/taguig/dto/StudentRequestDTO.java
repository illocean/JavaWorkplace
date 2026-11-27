package com.pup.taguig.dto;

import java.util.Date;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//2nd step

@NoArgsConstructor
@Getter
@Setter
public class StudentRequestDTO {
	private String firstName;
	private String lastName;
	private String middleName;
	private Date birthday;
}
