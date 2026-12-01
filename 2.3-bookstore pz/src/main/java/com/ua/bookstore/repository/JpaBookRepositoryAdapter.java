package com.ua.bookstore.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import com.ua.bookstore.domain.Book;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
@Profile("!inmemory")
public class JpaBookRepositoryAdapter implements BookRepository {
    private final BookJpaRepository jpa;

    public JpaBookRepositoryAdapter(BookJpaRepository jpa) { this.jpa = jpa; }

    @Override public Page<Book> findAll(Pageable pageable) { return jpa.findAll(pageable); }
    @Override public Page<Book> findByGenre(String genre, Pageable pageable) { return jpa.findByGenreIgnoreCase(genre, pageable); }
    @Override public List<Book> findAffordable() { return jpa.findAffordable(); }
    @Override public long countByAuthor(String author) { return jpa.countByAuthor(author); }
    @Override public List<Book> findAll() { return jpa.findAll(); }
    @Override public Optional<Book> findById(Long id) { return jpa.findById(id); }
    @Override public List<Book> findByGenre(String genre) { return jpa.findByGenreIgnoreCase(genre); }
    @Override public boolean deleteById(Long id) { return jpa.deleteExistingById(id) > 0; }
    @Override public Book save(Book book) { return jpa.save(book); }
}
