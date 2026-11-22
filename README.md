# Bookstore — backend інтернет-книгарні

Власний навчальний Spring Boot-проєкт для самостійної роботи до заняття 1.1.

## Технології

- Java 21
- Spring Boot 3.4.x
- Maven
- Spring Web

## Запуск

Потрібні JDK 21 та Maven. У корені проєкту виконайте:

```bash
mvn spring-boot:run
```

Застосунок буде доступний за адресою `http://localhost:8080`.

## Ендпоінти

| Метод | URL | Призначення |
|---|---|---|
| GET | `/api/books` | Отримати перелік книг у форматі карток |
| GET | `/api/books/{id}` | Отримати повну інформацію про книгу |

Приклади запитів наведено у файлі [`requests.md`](requests.md).

## Структура пакетів

```text
com.ua.bookstore
├── BookstoreApplication.java
├── config
│   └── BookSeeder.java
├── domain
│   └── Book.java
├── exception
│   └── BookNotFoundException.java
├── repository
│   ├── BookRepository.java
│   └── InMemoryBookRepository.java
├── service
│   ├── BookService.java
│   ├── BookServiceImpl.java
│   └── mapper
│       └── BookMapper.java
└── web
    ├── BookController.java
    └── dto
        ├── BookCardDto.java
        └── BookDetailDto.java
```

## Реалізація

- Доменна модель `Book` не містить Spring-анотацій.
- `BookRepository` та `BookService` є інтерфейсами на межах шарів.
- Залежності передаються через конструктори.
- Для переліку повертається `BookCardDto`, для одного запису — `BookDetailDto`.
- Дані зберігаються в пам'яті у `ConcurrentHashMap`.
- П'ять початкових книг додаються через `BookSeeder` під час запуску.
- Для неіснуючого ID повертається HTTP 404.

Сховище є тимчасовим: після перезапуску застосунку початкові записи додаються знову.
