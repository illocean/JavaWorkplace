package com.pup.taguig.repository;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.pup.taguig.model.Book;

@Mapper
public interface BookMapper {

	public Long addBook(Book book);
	
	public List<Book> retrieveAllBooks();
	
	public Book retrieveBookById(Long id);
	
	public Long updateBook(Book book);
	
	public Long deleteBookById(Long id);
	
	public int countByIsbn(String isbn);
	
	public int countByIsbnExcludingId(String isbn, Long id);
}
