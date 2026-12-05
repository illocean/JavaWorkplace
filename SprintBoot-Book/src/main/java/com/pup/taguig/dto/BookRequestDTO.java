package com.pup.taguig.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
public class BookRequestDTO {
	@NotBlank(message = "isbn must not be blank")
	private String isbn;
	@NotBlank(message = "title must not be blank")
	private String title;
	@NotBlank(message = "author must not be blank")
	private String author;
	@Min(value = 0, message = "price must not be negative")
	private double price;
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate publishedOn;
	@Min(value = 0, message = "quantity must not be negative")
	private int quantity;
}
