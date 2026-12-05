package com.pup.taguig.model;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Book {

	private Long id;
	private String isbn;
	private String title;
	private String author;
	private double price;
	private LocalDate publishedOn;
	private int quantity;
}
