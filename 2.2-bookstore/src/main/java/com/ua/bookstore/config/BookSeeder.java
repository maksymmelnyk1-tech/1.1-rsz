package com.ua.bookstore.config;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.repository.BookRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@org.springframework.context.annotation.Profile("inmemory")
public class BookSeeder implements ApplicationRunner {

    private final BookRepository repository;

    public BookSeeder(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!repository.findAll().isEmpty()) return;
        repository.save(new Book(null, "Кобзар", "Тарас Шевченко",
                new BigDecimal("250.00"), 1840, "/covers/kobzar.jpg",
                "Збірка поетичних творів Тараса Шевченка.", "Поезія"));

        repository.save(new Book(null, "Лісова пісня", "Леся Українка",
                new BigDecimal("180.00"), 1911, "/covers/lisova-pisnya.jpg",
                "Драма-феєрія про гармонію людини та природи.", "Драма"));

        repository.save(new Book(null, "Тіні забутих предків", "Михайло Коцюбинський",
                new BigDecimal("210.00"), 1911, "/covers/tini-zabutykh-predkiv.jpg",
                "Повість про життя гуцулів, кохання та традиції Карпат.", "Повість"));

        repository.save(new Book(null, "Місто", "Валер'ян Підмогильний",
                new BigDecimal("230.00"), 1928, "/covers/misto.jpg",
                "Роман про становлення особистості у великому місті.", "Роман"));

        repository.save(new Book(null, "Захар Беркут", "Іван Франко",
                new BigDecimal("195.00"), 1883, "/covers/zahar-berkut.jpg",
                "Історична повість про боротьбу громади за свободу.", "Історична повість"));
    }
}
