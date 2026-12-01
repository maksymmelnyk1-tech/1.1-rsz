package com.ua.bookstore.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import com.ua.bookstore.domain.Book;
import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryBookRepository implements BookRepository {

    private final Map<Long, Book> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Page<Book> findAll(Pageable pageable) {
        return paginate(findAll(), pageable);
    }

    @Override public Page<Book> findByGenre(String genre, Pageable pageable) {
        return paginate(new ArrayList<>(findByGenre(genre)), pageable);
    }
    @Override public List<Book> findAffordable() {
        return storage.values().stream().filter(b -> b.getPrice() != null && b.getPrice().compareTo(new java.math.BigDecimal("200")) <= 0)
                .sorted(java.util.Comparator.comparing(Book::getPrice).thenComparing(Book::getId)).toList();
    }
    @Override public long countByAuthor(String author) {
        return storage.values().stream().filter(b -> author.equalsIgnoreCase(b.getAuthor())).count();
    }
    private Page<Book> paginate(List<Book> books, Pageable pageable) {
        java.util.Comparator<Book> comparator = (a, b) -> 0;
        for (var order : pageable.getSort()) {
            java.util.Comparator<Book> next = switch (order.getProperty()) {
                case "id" -> comparing(Book::getId);
                case "title" -> comparing(Book::getTitle);
                case "author" -> comparing(Book::getAuthor);
                case "price" -> comparing(Book::getPrice);
                case "year" -> comparing(Book::getYear);
                case "genre" -> comparing(Book::getGenre);
                case "coverUrl" -> comparing(Book::getCoverUrl);
                case "description" -> comparing(Book::getDescription);
                default -> throw new IllegalArgumentException("Unknown sort property: " + order.getProperty());
            };
            comparator = comparator.thenComparing(order.isAscending() ? next : next.reversed());
        }
        books.sort(comparator.thenComparing(Book::getId));
        if (pageable.isUnpaged()) return new org.springframework.data.domain.PageImpl<>(books);
        int start = (int) Math.min(pageable.getOffset(), books.size());
        int end = (int) Math.min((long) start + pageable.getPageSize(), books.size());
        return new org.springframework.data.domain.PageImpl<>(books.subList(start, end), pageable, books.size());
    }

    private static <T extends Comparable<? super T>> java.util.Comparator<Book> comparing(java.util.function.Function<Book, T> getter) {
        return java.util.Comparator.comparing(getter, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder()));
    }

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Book> findByGenre(String genre) {
        return storage.values().stream()
                .filter(b -> genre.equalsIgnoreCase(b.getGenre()))
                .toList();
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(sequence.incrementAndGet());
        }
        storage.put(book.getId(), book);
        return book;
    }
}
