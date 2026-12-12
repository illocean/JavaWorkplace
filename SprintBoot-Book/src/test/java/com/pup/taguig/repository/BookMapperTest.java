package com.pup.taguig.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.pup.taguig.model.Book;

@SpringBootTest
public class BookMapperTest {

	@Autowired
	BookMapper bookMapper;
	
	Book inserted;
	
	@AfterEach
	public void cleanup() {
		if (inserted != null && inserted.getId() != null) {
			bookMapper.deleteBookById(inserted.getId());
		}
	}
	
	@Test
	public void addAndRetrieveBook() {
		Book book = new Book();
		inserted = book;
		
		book.setIsbn("978-971-0001");
		book.setTitle("Noli Me Tangere");
		book.setAuthor("Jose Rizal");
		book.setPrice(350.00);
		book.setPublishedOn(LocalDate.of(1887, 3, 21));
		book.setQuantity(10);
		
		bookMapper.addBook(book);
		
		assertNotNull(book.getId());
		
		Book fetched = bookMapper.retrieveBookById(book.getId());
		
		assertNotNull(fetched);
		assertEquals("Noli Me Tangere", fetched.getTitle());
		assertEquals(LocalDate.of(1887, 3, 21), fetched.getPublishedOn());
		
		List<Book> all = bookMapper.retrieveAllBooks();
		assertEquals(1, all.size());
		
		bookMapper.deleteBookById(book.getId());
		inserted = null;
		
		assertNull(bookMapper.retrieveBookById(book.getId()));
	}

}
