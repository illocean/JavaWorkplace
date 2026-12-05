package com.pup.taguig.service;

import java.util.List;

import com.pup.taguig.dto.BookRequestDTO;
import com.pup.taguig.dto.BookResponseDTO;

public interface BookService {

	public List<BookResponseDTO> retrieveAllBooks();
	
	public BookResponseDTO retrieveBookById(Long id);
	
	public Long addBook(BookRequestDTO request);
	
	public Long updateBook(Long id, BookRequestDTO request);
	
	public Long deleteBookById(Long id);
}
