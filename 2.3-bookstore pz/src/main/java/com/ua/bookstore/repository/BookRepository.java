package com.ua.bookstore.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import com.ua.bookstore.domain.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {

    List<Book> findAll();

    Page<Book> findAll(Pageable pageable);

    Page<Book> findByGenre(String genre, Pageable pageable);

    List<Book> findAffordable();
    long countByAuthor(String author);

    Optional<Book> findById(Long id);

    List<Book> findByGenre(String genre);

    boolean deleteById(Long id);

    Book save(Book book);
}
