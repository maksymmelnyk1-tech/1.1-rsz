package com.ua.bookstore;
import com.ua.bookstore.domain.Book;
import com.ua.bookstore.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookstoreApplicationTests extends AbstractPostgresIntegrationTest {
    @Autowired BookRepository repository;
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;
    @BeforeEach void clean() { jdbc.execute("TRUNCATE TABLE books RESTART IDENTITY"); }
    private Book add(int n, String genre) {
        return repository.save(new Book(null, "Book " + n, "Author", BigDecimal.valueOf(n * 10L), 2024, null, null, genre));
    }
    @Test void migrationsApplied() {
        assertThat(jdbc.queryForObject("SELECT count(*) FROM databasechangelog", Long.class)).isEqualTo(5L);
    }
    @Test void paginationAndSorting() throws Exception {
        for (int i=1; i<=25; i++) add(i, "Test");
        mvc.perform(get("/api/books/page").param("size","10").param("sort","price,desc"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(10))
            .andExpect(jsonPath("$.content[0].price").value(250)).andExpect(jsonPath("$.totalElements").value(25))
            .andExpect(jsonPath("$.totalPages").value(3));
        mvc.perform(get("/api/books/page").param("page","1").param("size","10").param("sort","price,desc"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].price").value(150));
    }
    @Test void filteredPage() throws Exception {
        add(1,"Poetry"); add(2,"Poetry"); add(3,"Prose");
        mvc.perform(get("/api/books/page").param("genre","poetry").param("size","1").param("sort","price,desc"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(2))
            .andExpect(jsonPath("$.content[0].price").value(20));
    }
    @Test void postgresCrud() throws Exception {
        String body = """
            {"title":"Created","author":"Author","price":120,"genre":"Test"}
            """;
        mvc.perform(post("/api/books").contentType("application/json").content(body)).andExpect(status().isCreated());
        Long id = repository.findAll().getFirst().getId();
        mvc.perform(get("/api/books/{id}",id)).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Created"));
        mvc.perform(put("/api/books/{id}",id).contentType("application/json").content(body.replace("Created","Updated"))).andExpect(status().isOk());
        assertThat(repository.findById(id).orElseThrow().getTitle()).isEqualTo("Updated");
        mvc.perform(delete("/api/books/{id}",id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/books/{id}",id)).andExpect(status().isNotFound());
    }
    @Test void viewAndFunction() throws Exception {
        add(10,"Test"); add(30,"Test");
        mvc.perform(get("/api/books/affordable")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/books/count-by-author").param("author","author")).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(2));
    }
}
