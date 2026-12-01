package com.ua.bookstore.service;

import org.springframework.data.domain.Pageable;
import com.ua.bookstore.web.dto.PageDto;

import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;

import java.util.List;

public interface BookService {

    List<BookCardDto> findAll(String genre);

    PageDto<BookCardDto> page(Pageable pageable);

    PageDto<BookCardDto> page(String genre, Pageable pageable);
    List<BookCardDto> affordable();
    long countByAuthor(String author);

    BookDetailDto findById(Long id);

    BookDetailDto create(BookRequest request);

    BookDetailDto update(Long id, BookRequest request);

    void delete(Long id);
}
