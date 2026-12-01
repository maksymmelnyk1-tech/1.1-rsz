package com.ua.bookstore.service;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.exception.BookNotFoundException;
import com.ua.bookstore.repository.BookRepository;
import com.ua.bookstore.service.mapper.BookMapper;
import com.ua.bookstore.web.dto.BookDetailDto;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class BookServiceImplTest {
    private final BookRepository repository = mock(BookRepository.class);
    private final BookMapper mapper = new BookMapper();
    private final BookService service = new BookServiceImpl(repository, mapper);

    @Test
    void findById_returnsBook() {
        Book book = new Book(1L, "Кобзар", "Шевченко", new BigDecimal("250"),
                1840, "/covers/k.jpg", "Опис", "Поезія");
        when(repository.findById(1L)).thenReturn(Optional.of(book));
        BookDetailDto dto = service.findById(1L);
        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.title()).isEqualTo("Кобзар");
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(BookNotFoundException.class);
    }
}
