package com.pup.taguig.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class BookResponseDTO {
	private Long id;
	private String isbn;
	private String title;
	private String author;
	private double price;
	private LocalDate publishedOn;
	private int quantity;
	private int yearsSincePublished;

}
