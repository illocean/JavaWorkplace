package com.pup.taguig.controller;

import java.net.URI;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pup.taguig.dto.BookRequestDTO;
import com.pup.taguig.dto.BookResponseDTO;
import com.pup.taguig.service.impl.BookServiceImpl;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {
	
	@Autowired
	private BookServiceImpl service;
	
	@GetMapping
	public List<BookResponseDTO> getAllBooks() {
		return service.retrieveAllBooks();
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<BookResponseDTO> getBookById(@PathVariable Long id) {
		BookResponseDTO book = service.retrieveBookById(id);
		
		if (book == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
		return ResponseEntity.ok(book);
	}
	
	@PostMapping
	public ResponseEntity<Long> addBook(@Valid @RequestBody BookRequestDTO book) {
		if (service.isbnExists(book.getIsbn())) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
		
		Long id = service.addBook(book);
		
		return ResponseEntity.created(URI.create("/api/books/" + id)).body(id);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<Long> updateBook(@PathVariable Long id, @Valid @RequestBody BookRequestDTO book) {
		if (service.retrieveBookById(id) == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
		
		if (service.isbnExistsForOther(id, book.getIsbn())) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
		
		Long result = service.updateBook(id, book);
		
		if (result == null || result == 0) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
		return ResponseEntity.ok(result);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
		Long result = service.deleteBookById(id);
		
		if (result == null || result == 0) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
		return ResponseEntity.noContent().build();
	}
	
	@GetMapping("/search")
	public List<BookResponseDTO> search(@RequestParam String author) {
		
		List<BookResponseDTO> FilteredBooks = null;
		
		FilteredBooks = service.retrieveAllBooks()
												.stream()
												.filter(book -> book.getAuthor()
												.toLowerCase()
												.contains(author.toLowerCase()))
												//.map(book -> BookResponseDTO.from(book))
												.toList();
 		
		return FilteredBooks;
	}
}
