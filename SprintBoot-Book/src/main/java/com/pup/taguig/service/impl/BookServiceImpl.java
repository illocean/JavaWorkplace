package com.pup.taguig.service.impl;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.pup.taguig.dto.BookRequestDTO;
import com.pup.taguig.dto.BookResponseDTO;
import com.pup.taguig.model.Book;
import com.pup.taguig.repository.BookMapper;
import com.pup.taguig.service.BookService;

@Service
public class BookServiceImpl implements BookService {

	@Autowired
	BookMapper bookMapper;
	
	@Override
	public List<BookResponseDTO> retrieveAllBooks() {

		List<Book> books = new ArrayList<Book>();
		
		books = bookMapper.retrieveAllBooks();
		
		return books.stream()
			.map(this::toResponseDTO)
			.collect(Collectors.toList());
	}

	@Override
	public BookResponseDTO retrieveBookById(Long id) {
		Book book = bookMapper.retrieveBookById(id);
		
		if (book == null) {
			return null;
		}
		return toResponseDTO(book);
	}

	@Override
	public Long addBook(BookRequestDTO request) {
		Book book = new Book();
		
		transfer(request, book);
		
		bookMapper.addBook(book);
		return book.getId();
	}

	@Override
	public Long updateBook(Long id, BookRequestDTO request) {
		Book existing = bookMapper.retrieveBookById(id);
		
		if (existing == null) {
			return null;
		}
		
		transfer(request, existing);
		existing.setId(id);
		
		return bookMapper.updateBook(existing);
	}

	@Override
	public Long deleteBookById(Long id) {
		return bookMapper.deleteBookById(id);
	}

	public boolean isbnExists(String isbn) {
		return bookMapper.countByIsbn(isbn) > 0;
	}
	
	public boolean isbnExistsForOther(Long id, String isbn) {
		return bookMapper.countByIsbnExcludingId(isbn, id) > 0;
	}

	private void transfer(BookRequestDTO request, Book book) {
		book.setIsbn(request.getIsbn());
		book.setTitle(request.getTitle());
		book.setAuthor(request.getAuthor());
		book.setPrice(request.getPrice());
		book.setPublishedOn(request.getPublishedOn());
		book.setQuantity(request.getQuantity());
	}

	private BookResponseDTO toResponseDTO(Book book) {
		BookResponseDTO response = new BookResponseDTO();
		
		response.setId(book.getId());
		response.setIsbn(book.getIsbn());
		response.setTitle(book.getTitle());
		response.setAuthor(book.getAuthor());
		response.setPrice(book.getPrice());
		response.setPublishedOn(book.getPublishedOn());
		response.setQuantity(book.getQuantity());
		response.setYearsSincePublished(calculateYearsSincePublished(book.getPublishedOn()));
		
		return response;
	}

	private int calculateYearsSincePublished(LocalDate publishedOn) {
		if (publishedOn == null) {
			return 0;
		}
		return Period.between(publishedOn, LocalDate.now()).getYears();
	}

}
