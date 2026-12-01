package com.ua.bookstore.repository;

import com.ua.bookstore.domain.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface BookJpaRepository extends JpaRepository<Book, Long> {
    List<Book> findByGenreIgnoreCase(String genre);

    org.springframework.data.domain.Page<Book> findByGenreIgnoreCase(String genre, org.springframework.data.domain.Pageable pageable);

    @Query(value = "SELECT * FROM books_affordable ORDER BY price, id", nativeQuery = true)
    List<Book> findAffordable();

    @Query(value = "SELECT count_books_by_author(:author)", nativeQuery = true)
    long countByAuthor(@Param("author") String author);

    @Modifying
    @Transactional
    @Query("delete from Book b where b.id = :id")
    int deleteExistingById(@Param("id") Long id);
}
