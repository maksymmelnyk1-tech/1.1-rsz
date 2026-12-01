package com.ua.bookstore.repository;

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

    @Override public List<Book> findAll() { return jpa.findAll(); }
    @Override public Optional<Book> findById(Long id) { return jpa.findById(id); }
    @Override public List<Book> findByGenre(String genre) { return jpa.findByGenreIgnoreCase(genre); }
    @Override public boolean deleteById(Long id) { return jpa.deleteExistingById(id) > 0; }
    @Override public Book save(Book book) { return jpa.save(book); }
}
