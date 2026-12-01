package com.ua.bookstore.service;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.exception.BookNotFoundException;
import com.ua.bookstore.repository.BookRepository;
import com.ua.bookstore.service.mapper.BookMapper;
import com.ua.bookstore.web.dto.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

class BookServiceImplTest {
    private final BookRepository repository = mock(BookRepository.class);
    private final BookMapper mapper = mock(BookMapper.class);
    private final BookService service = new BookServiceImpl(repository, mapper);

    @Test
    void findById_returnsBook() {
        Book book = new Book(1L, "Кобзар", "Шевченко", new BigDecimal("250"),
                1840, "/covers/k.jpg", "Опис", "Поезія");
        when(repository.findById(1L)).thenReturn(Optional.of(book));
        when(mapper.toDetail(book)).thenReturn(detail(1L));
        BookDetailDto dto = service.findById(1L);
        verify(mapper).toDetail(book);
        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.title()).isEqualTo("Кобзар");
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(BookNotFoundException.class);
        verifyNoInteractions(mapper);
    }

    private BookDetailDto detail(Long id) {
        return new BookDetailDto(id, "Кобзар", "Шевченко", new BigDecimal("250"),
                1840, "/covers/k.jpg", "Опис", "Поезія");
    }

    private BookRequest request() {
        return new BookRequest("Кобзар", "Шевченко", new BigDecimal("250"),
                1840, "Поезія", "/covers/k.jpg", "Опис");
    }

    @Test
    void create_savesAndReturnsAssignedId() {
        BookRequest request = request();
        Book book = new Book();
        Book saved = new Book();
        saved.setId(7L);
        when(mapper.toDomain(request)).thenReturn(book);
        when(repository.save(book)).thenAnswer(invocation -> {
            assertThat(book.getId()).isNull();
            return saved;
        });
        when(mapper.toDetail(saved)).thenReturn(detail(7L));
        assertThat(service.create(request).id()).isEqualTo(7L);
        verify(repository).save(book);
        verify(mapper).toDetail(saved);
    }

    @Test
    void findAll_mapsCards() {
        Book book = new Book();
        BookCardDto card = new BookCardDto(1L, "Кобзар", "Шевченко", new BigDecimal("250"), "/covers/k.jpg");
        when(repository.findAll()).thenReturn(List.of(book));
        when(mapper.toCard(book)).thenReturn(card);
        assertThat(service.findAll(null)).containsExactly(card);
        verify(repository).findAll();
    }

    @Test
    void findAll_filtersByGenre() {
        when(repository.findByGenre("Поезія")).thenReturn(List.of());
        assertThat(service.findAll("Поезія")).isEmpty();
        verify(repository).findByGenre("Поезія");
        verify(repository, never()).findAll();
    }

    @Test
    void update_preservesId() {
        BookRequest request = request();
        Book book = new Book();
        when(repository.findById(1L)).thenReturn(Optional.of(new Book()));
        when(mapper.toDomain(request)).thenReturn(book);
        when(repository.save(book)).thenAnswer(invocation -> {
            assertThat(book.getId()).isEqualTo(1L);
            return book;
        });
        when(mapper.toDetail(book)).thenReturn(detail(1L));
        assertThat(service.update(1L, request).id()).isEqualTo(1L);
        verify(repository).save(book);
    }

    @Test
    void update_missingThrows() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(999L, request())).isInstanceOf(BookNotFoundException.class);
        verify(repository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void delete_existingSucceeds() {
        when(repository.deleteById(1L)).thenReturn(true);
        service.delete(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void delete_missingThrows() {
        when(repository.deleteById(999L)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(999L)).isInstanceOf(BookNotFoundException.class);
    }
}
