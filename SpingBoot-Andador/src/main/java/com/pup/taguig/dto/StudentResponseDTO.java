package com.pup.taguig.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class StudentResponseDTO {
	private Long studentNum;
	private String firstName;
	private String lastName;
	private String middleName;
	private int age;

}
