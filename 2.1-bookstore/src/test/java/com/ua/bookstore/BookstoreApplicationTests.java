package com.ua.bookstore;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class BookstoreApplicationTests {
    @Autowired BookRepository repository;

    @Test
    void contextLoads() { }

    @Test
    void postgresCrudAndGenreFilter() {
        Book saved = repository.save(new Book(null, "Тестова книга", "Автор",
                new BigDecimal("199.00"), 2024, "/covers/test.jpg", "Опис", "Тестовий жанр"));
        Long id = saved.getId();
        assertThat(id).isNotNull();
        try {
            assertThat(repository.findById(id)).isPresent();
            assertThat(repository.findByGenre("тестовий жанр")).extracting(Book::getId).contains(id);
            saved.setTitle("Оновлена тестова книга");
            repository.save(saved);
            assertThat(repository.findById(id).orElseThrow().getTitle()).isEqualTo("Оновлена тестова книга");
        } finally {
            assertThat(repository.deleteById(id)).isTrue();
        }
        assertThat(repository.findById(id)).isEmpty();
        assertThat(repository.deleteById(id)).isFalse();
    }
}
