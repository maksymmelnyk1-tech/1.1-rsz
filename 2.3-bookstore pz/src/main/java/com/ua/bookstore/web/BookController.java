package com.ua.bookstore.web;

import org.springframework.data.domain.Pageable;
import com.ua.bookstore.web.dto.PageDto;

import com.ua.bookstore.service.BookService;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookCardDto> list(@RequestParam(required = false) String genre) {
        return bookService.findAll(genre);
    }

    @GetMapping("/page")
    public PageDto<BookCardDto> page(@RequestParam(required = false) String genre, Pageable pageable) {
        return genre == null || genre.isBlank() ? bookService.page(pageable) : bookService.page(genre, pageable);
    }

    @GetMapping("/affordable")
    public List<BookCardDto> affordable() { return bookService.affordable(); }

    @GetMapping("/count-by-author")
    public java.util.Map<String, Long> countByAuthor(@RequestParam String author) {
        return java.util.Map.of("count", bookService.countByAuthor(author));
    }

    @GetMapping("/{id}")
    public BookDetailDto getOne(@PathVariable Long id) {
        return bookService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDetailDto create(@Valid @RequestBody BookRequest request) {
        return bookService.create(request);
    }

    @PutMapping("/{id}")
    public BookDetailDto update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return bookService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
