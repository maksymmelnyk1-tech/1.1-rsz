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

    @Modifying
    @Transactional
    @Query("delete from Book b where b.id = :id")
    int deleteExistingById(@Param("id") Long id);
}
