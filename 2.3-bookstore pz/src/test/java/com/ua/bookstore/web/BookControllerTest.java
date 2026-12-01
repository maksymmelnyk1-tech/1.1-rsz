package com.ua.bookstore.web;

import com.ua.bookstore.exception.BookNotFoundException;
import com.ua.bookstore.service.BookService;
import com.ua.bookstore.web.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockBean private BookService bookService;

    @Test
    void list_returnsBooks() throws Exception {
        when(bookService.findAll(null)).thenReturn(List.of(
                new BookCardDto(1L, "Кобзар", "Шевченко", new BigDecimal("250"), "/covers/k.jpg")));
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Кобзар"));
    }

    @Test
    void getOne_returns404WhenMissing() throws Exception {
        when(bookService.findById(999L)).thenThrow(new BookNotFoundException(999L));
        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void create_returns400WhenInvalid() throws Exception {
        mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title":"", "author":"Автор", "price":-10}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details.length()").value(2));
        verifyNoInteractions(bookService);
    }

    @Test
    void update_returns400WhenInvalid() throws Exception {
        mockMvc.perform(put("/api/books/1").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title":"", "author":"Автор", "price":-10}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
        verifyNoInteractions(bookService);
    }

    private static final String VALID_JSON = """
            {"title":"Кобзар","author":"Шевченко","price":250,"year":1840,"genre":"Поезія"}
            """;

    private BookDetailDto detail(Long id) {
        return new BookDetailDto(id, "Кобзар", "Шевченко", new BigDecimal("250"),
                1840, null, null, "Поезія");
    }

    @Test
    void getOne_returnsDetails() throws Exception {
        when(bookService.findById(1L)).thenReturn(detail(1L));
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.genre").value("Поезія"));
    }

    @Test
    void create_returns201() throws Exception {
        when(bookService.create(any(BookRequest.class))).thenReturn(detail(6L));
        mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.title").value("Кобзар"));
        verify(bookService).create(any(BookRequest.class));
    }

    @Test
    void update_returns200() throws Exception {
        when(bookService.update(eq(1L), any(BookRequest.class))).thenReturn(detail(1L));
        mockMvc.perform(put("/api/books/1").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        verify(bookService).update(eq(1L), any(BookRequest.class));
    }

    @Test
    void update_returns404WhenMissing() throws Exception {
        when(bookService.update(eq(999L), any(BookRequest.class))).thenThrow(new BookNotFoundException(999L));
        mockMvc.perform(put("/api/books/999").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Книгу з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        verify(bookService).delete(1L);
    }

    @Test
    void delete_returns404WhenMissing() throws Exception {
        doThrow(new BookNotFoundException(999L)).when(bookService).delete(999L);
        mockMvc.perform(delete("/api/books/999"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Книгу з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void list_passesGenreFilter() throws Exception {
        when(bookService.findAll("Поезія")).thenReturn(List.of());
        mockMvc.perform(get("/api/books").param("genre", "Поезія"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        verify(bookService).findAll("Поезія");
    }
    @Test
    void page_returnsMetadata() throws Exception {
        var pageable = org.springframework.data.domain.PageRequest.of(0, 2,
                org.springframework.data.domain.Sort.by("price").descending());
        when(bookService.page(pageable)).thenReturn(new com.ua.bookstore.web.dto.PageDto<>(
                List.of(new BookCardDto(1L, "Кобзар", "Шевченко", new BigDecimal("250"), "/covers/k.jpg")),
                0, 2, 1, 1));
        mockMvc.perform(get("/api/books/page").param("size", "2").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Кобзар"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

}
