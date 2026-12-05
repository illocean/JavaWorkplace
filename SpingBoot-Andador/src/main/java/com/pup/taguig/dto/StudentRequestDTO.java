package com.pup.taguig.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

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
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate birthDate;
}
